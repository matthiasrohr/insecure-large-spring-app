package com.example.appsecverificationtarget.web;

import com.example.appsecverificationtarget.crypto.LegacyPasswordService;
import com.example.appsecverificationtarget.domain.AppUser;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class AdminUsersPageController {

    private final AppUserRepository appUserRepository;
    private final UiModelSupport uiModelSupport;
    private final UserDetailsManager userDetailsManager;
    private final PasswordEncoder passwordEncoder;
    private final LegacyPasswordService legacyPasswordService;

    public AdminUsersPageController(
            AppUserRepository appUserRepository,
            UiModelSupport uiModelSupport,
            UserDetailsManager userDetailsManager,
            PasswordEncoder passwordEncoder,
            LegacyPasswordService legacyPasswordService
    ) {
        this.appUserRepository = appUserRepository;
        this.uiModelSupport = uiModelSupport;
        this.userDetailsManager = userDetailsManager;
        this.passwordEncoder = passwordEncoder;
        this.legacyPasswordService = legacyPasswordService;
    }

    @GetMapping("/admin/users")
    public String users(Authentication authentication, Model model) {
        uiModelSupport.addAccount(model, authentication, "admin-users");
        model.addAttribute("users", appUserRepository.findAll());
        return "admin-users";
    }

    @PostMapping("/admin/users")
    public String create(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String role,
            @RequestParam(defaultValue = "false") boolean admin,
            RedirectAttributes redirectAttributes
    ) {
        AppUser saved = appUserRepository.save(new AppUser(
                username,
                email,
                legacyPasswordService.hashForAudit(password),
                role,
                admin
        ));
        if (!userDetailsManager.userExists(saved.getUsername())) {
            userDetailsManager.createUser(User.withUsername(saved.getUsername())
                    .password(passwordEncoder.encode(password))
                    .roles(saved.getRole())
                    .build());
        }
        redirectAttributes.addAttribute("created", "true");
        return "redirect:/admin/users";
    }

    @GetMapping("/admin/users/{id}")
    public String edit(@PathVariable Long id, Authentication authentication, Model model) {
        AppUser user = appUserRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        uiModelSupport.addAccount(model, authentication, "admin-users");
        model.addAttribute("editUser", user);
        return "admin-user-edit";
    }

    @PostMapping("/admin/users/{id}")
    public String update(
            @PathVariable Long id,
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam(required = false) String password,
            @RequestParam String role,
            @RequestParam(defaultValue = "false") boolean admin
    ) {
        AppUser user = appUserRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String previousUsername = user.getUsername();
        user.setUsername(username);
        user.setEmail(email);
        user.setRole(role);
        user.setAdmin(admin);
        if (password != null && !password.isBlank()) {
            user.setPasswordHash(legacyPasswordService.hashForAudit(password));
        }
        appUserRepository.save(user);

        String encodedPassword = password == null || password.isBlank()
                ? existingEncodedPassword(previousUsername)
                : passwordEncoder.encode(password);
        if (!previousUsername.equals(username) && userDetailsManager.userExists(previousUsername)) {
            userDetailsManager.deleteUser(previousUsername);
        }
        if (userDetailsManager.userExists(username)) {
            userDetailsManager.updateUser(User.withUsername(username)
                    .password(encodedPassword)
                    .roles(role)
                    .build());
        } else {
            userDetailsManager.createUser(User.withUsername(username)
                    .password(encodedPassword)
                    .roles(role)
                    .build());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/delete")
    public String delete(@PathVariable Long id) {
        appUserRepository.findById(id).ifPresent(user -> {
            appUserRepository.delete(user);
            if (userDetailsManager.userExists(user.getUsername())) {
                userDetailsManager.deleteUser(user.getUsername());
            }
        });
        return "redirect:/admin/users";
    }

    private String existingEncodedPassword(String username) {
        if (!userDetailsManager.userExists(username)) {
            return passwordEncoder.encode("password");
        }
        UserDetails userDetails = userDetailsManager.loadUserByUsername(username);
        return userDetails.getPassword();
    }
}

package com.example.appsecverificationtarget.web;

import com.example.appsecverificationtarget.crypto.LegacyPasswordService;
import com.example.appsecverificationtarget.domain.AppUser;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfilePageController {

    private final AppUserRepository appUserRepository;
    private final UiModelSupport uiModelSupport;
    private final UserDetailsManager userDetailsManager;
    private final PasswordEncoder passwordEncoder;
    private final LegacyPasswordService legacyPasswordService;

    public ProfilePageController(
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

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        AppUser user = appUserRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        uiModelSupport.addAccount(model, authentication, "profile");
        model.addAttribute("profileUser", user);
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(
            Authentication authentication,
            @RequestParam String email,
            @RequestParam(required = false) String password,
            RedirectAttributes redirectAttributes
    ) {
        AppUser user = appUserRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        user.setEmail(email);
        if (password != null && !password.isBlank()) {
            user.setPasswordHash(legacyPasswordService.hashForAudit(password));
            userDetailsManager.updateUser(User.withUsername(user.getUsername())
                    .password(passwordEncoder.encode(password))
                    .roles(user.getRole())
                    .build());
        }
        appUserRepository.save(user);
        redirectAttributes.addAttribute("saved", "true");
        return "redirect:/profile";
    }
}

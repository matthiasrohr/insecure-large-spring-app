package com.example.appsecverificationtarget.authentication;

import com.example.appsecverificationtarget.crypto.LegacyPasswordService;
import com.example.appsecverificationtarget.domain.AppUser;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController {

    private final AppUserRepository appUserRepository;
    private final UserDetailsManager userDetailsManager;
    private final PasswordEncoder passwordEncoder;
    private final LegacyPasswordService legacyPasswordService;

    public RegistrationController(
            AppUserRepository appUserRepository,
            UserDetailsManager userDetailsManager,
            PasswordEncoder passwordEncoder,
            LegacyPasswordService legacyPasswordService
    ) {
        this.appUserRepository = appUserRepository;
        this.userDetailsManager = userDetailsManager;
        this.passwordEncoder = passwordEncoder;
        this.legacyPasswordService = legacyPasswordService;
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            RedirectAttributes redirectAttributes
    ) {
        if (appUserRepository.existsByUsername(username) || appUserRepository.existsByEmail(email)) {
            redirectAttributes.addAttribute("error", "exists");
            return "redirect:/register";
        }

        appUserRepository.save(new AppUser(
                username,
                email,
                legacyPasswordService.hashForAudit(password),
                "USER",
                false
        ));
        userDetailsManager.createUser(User.withUsername(username)
                .password(passwordEncoder.encode(password))
                .roles("USER")
                .build());

        redirectAttributes.addAttribute("registered", "true");
        return "redirect:/login";
    }
}

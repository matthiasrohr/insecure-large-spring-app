package com.example.appsecverificationtarget.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

@Component
public class UiModelSupport {

    public void addAccount(Model model, Authentication authentication, String activeSection) {
        boolean admin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        model.addAttribute("username", authentication.getName());
        model.addAttribute("roles", authentication.getAuthorities().stream().map(Object::toString).toList());
        model.addAttribute("admin", admin);
        model.addAttribute("activeSection", activeSection);
    }
}

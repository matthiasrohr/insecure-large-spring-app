package com.example.appsecverificationtarget.web;

import com.example.appsecverificationtarget.domain.AppUser;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class UserDirectoryController {

    private final AppUserRepository appUserRepository;
    private final UiModelSupport uiModelSupport;

    public UserDirectoryController(AppUserRepository appUserRepository, UiModelSupport uiModelSupport) {
        this.appUserRepository = appUserRepository;
        this.uiModelSupport = uiModelSupport;
    }

    @GetMapping("/users/{id}")
    public String detail(@PathVariable Long id, Authentication authentication, Model model) {
        AppUser user = appUserRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        uiModelSupport.addAccount(model, authentication, "profile");
        model.addAttribute("viewUser", user);
        return "user-detail";
    }
}

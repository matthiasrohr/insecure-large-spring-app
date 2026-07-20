package com.example.appsecverificationtarget.csrf;

import com.example.appsecverificationtarget.web.UiModelSupport;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CsrfSettingsController {

    private final CsrfTokenService csrfTokenService;
    private final ContactPreferenceStore contactPreferenceStore;
    private final UiModelSupport uiModelSupport;

    public CsrfSettingsController(
            CsrfTokenService csrfTokenService,
            ContactPreferenceStore contactPreferenceStore,
            UiModelSupport uiModelSupport
    ) {
        this.csrfTokenService = csrfTokenService;
        this.contactPreferenceStore = contactPreferenceStore;
        this.uiModelSupport = uiModelSupport;
    }

    @GetMapping("/csrf/settings")
    public String settings(Authentication authentication, HttpSession session, Model model) {
        uiModelSupport.addAccount(model, authentication, "profile");
        model.addAttribute("formToken", csrfTokenService.issueToken(session));
        model.addAttribute("contactEmail", contactPreferenceStore.get(authentication.getName()));
        return "csrf-settings";
    }

    @PostMapping("/csrf/settings")
    public String update(
            Authentication authentication,
            @RequestParam(required = false) String formToken,
            @RequestParam String contactEmail,
            RedirectAttributes redirectAttributes
    ) {
        if (formToken == null || formToken.isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Missing form token");
        }
        contactPreferenceStore.update(authentication.getName(), contactEmail);
        redirectAttributes.addAttribute("updated", "true");
        return "redirect:/csrf/settings";
    }
}

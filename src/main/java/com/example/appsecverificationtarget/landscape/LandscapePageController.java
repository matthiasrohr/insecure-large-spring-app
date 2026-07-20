package com.example.appsecverificationtarget.landscape;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.appsecverificationtarget.web.UiModelSupport;

@Controller
public class LandscapePageController {
    private final LandscapeOperations operations;
    private final UiModelSupport uiModelSupport;

    public LandscapePageController(LandscapeOperations operations, UiModelSupport uiModelSupport) {
        this.operations = operations;
        this.uiModelSupport = uiModelSupport;
    }

    @GetMapping("/landscape")
    public String landscape(Authentication authentication, Model model) {
        uiModelSupport.addAccount(model, authentication, "landscape");
        boolean canManage = authentication.getAuthorities().stream().map(Object::toString)
                .anyMatch(role -> role.equals("ROLE_ADMIN") || role.equals("ROLE_CLIENT_MANAGER") || role.equals("ROLE_OPERATIONS") || role.equals("ROLE_TENANT_ADMIN"));
        model.addAttribute("canManageLandscape", canManage);
        model.addAttribute("services", operations.services());
        model.addAttribute("clients", operations.clients());
        return "landscape";
    }

    @PostMapping("/landscape/services/{serviceCode}/status")
    @PreAuthorize("hasAnyRole('ADMIN','OPERATIONS','TENANT_ADMIN')")
    public String changeServiceStatus(@PathVariable String serviceCode, @RequestParam String status, RedirectAttributes redirectAttributes) {
        operations.changeServiceStatus(serviceCode, status);
        redirectAttributes.addFlashAttribute("message", serviceCode + " is now " + status.toUpperCase());
        return "redirect:/landscape";
    }

    @PostMapping("/landscape/clients")
    @PreAuthorize("hasAnyRole('ADMIN','CLIENT_MANAGER')")
    public String registerClient(@RequestParam String clientId, @RequestParam String channel, @RequestParam String tenant,
                                 @RequestParam(defaultValue = "false") boolean trusted, RedirectAttributes redirectAttributes) {
        try {
            operations.registerClient(clientId, channel, tenant, trusted);
            redirectAttributes.addFlashAttribute("message", "Client " + clientId + " registered");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/landscape";
    }
}

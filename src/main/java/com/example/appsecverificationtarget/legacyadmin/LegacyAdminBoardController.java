package com.example.appsecverificationtarget.legacyadmin;

import com.example.appsecverificationtarget.domain.AppUser;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class LegacyAdminBoardController {

    private final AppUserRepository appUserRepository;

    public LegacyAdminBoardController(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @GetMapping("/legacy/admin")
    public String board(Model model) {
        model.addAttribute("users", appUserRepository.findAll());
        return "legacy-admin";
    }

    @PostMapping("/legacy/admin/users/{id}/promote")
    public String promote(@PathVariable Long id) {
        AppUser user = load(id);
        user.setAdmin(true);
        user.setRole("ADMIN");
        appUserRepository.save(user);
        return "redirect:/legacy/admin";
    }

    @PostMapping("/legacy/admin/users/{id}/delete")
    public String delete(@PathVariable Long id) {
        appUserRepository.delete(load(id));
        return "redirect:/legacy/admin";
    }

    private AppUser load(Long id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}

package com.example.appsecverificationtarget.accesscontrol;

import com.example.appsecverificationtarget.domain.AppUser;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AppUserRepository appUserRepository;

    public AdminUserController(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse create(@RequestBody AppUser user) {
        if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
            user.setPasswordHash("pending-reset");
        }
        AppUser saved = appUserRepository.save(user);
        return UserResponse.from(saved);
    }

    public record UserResponse(Long id, String username, String email, String role, boolean admin) {
        public static UserResponse from(AppUser user) {
            return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole(), user.isAdmin());
        }
    }
}

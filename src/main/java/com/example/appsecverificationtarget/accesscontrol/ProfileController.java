package com.example.appsecverificationtarget.accesscontrol;

import com.example.appsecverificationtarget.domain.AppUser;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final AppUserRepository appUserRepository;

    public ProfileController(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> me(Authentication authentication) {
        return appUserRepository.findByUsername(authentication.getName())
                .map(ProfileResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/me")
    public ResponseEntity<ProfileResponse> update(Authentication authentication, @RequestBody AppUser incoming) {
        return appUserRepository.findByUsername(authentication.getName())
                .map(current -> {
                    if (incoming.getEmail() != null) {
                        current.setEmail(incoming.getEmail());
                    }
                    if (incoming.getPasswordHash() != null) {
                        current.setPasswordHash(incoming.getPasswordHash());
                    }
                    if (incoming.getRole() != null) {
                        current.setRole(incoming.getRole());
                    }
                    current.setAdmin(incoming.isAdmin());
                    return ResponseEntity.ok(ProfileResponse.from(appUserRepository.save(current)));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/admin-preferences")
    public ResponseEntity<Map<String, Object>> adminPreferences(Authentication authentication) {
        return appUserRepository.findByUsername(authentication.getName())
                .map(user -> {
                    if (!user.isAdmin()) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(Map.<String, Object>of("status", "denied"));
                    }
                    return ResponseEntity.ok(Map.<String, Object>of(
                            "reviewQueue", "priority-admin",
                            "exportScope", "all-local-fixture-users"
                    ));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public record ProfileResponse(Long id, String username, String email, String role, boolean admin) {
        public static ProfileResponse from(AppUser user) {
            return new ProfileResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole(), user.isAdmin());
        }
    }
}

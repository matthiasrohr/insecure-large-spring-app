package com.example.appsecverificationtarget.accesscontrol;

import com.example.appsecverificationtarget.domain.AppUser;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserAccessController {

    private final AppUserRepository appUserRepository;

    public UserAccessController(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserProfile> get(@PathVariable Long id) {
        return appUserRepository.findById(id)
                .map(UserProfile::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public record UserProfile(Long id, String username, String email, String role, boolean admin) {
        public static UserProfile from(AppUser user) {
            return new UserProfile(user.getId(), user.getUsername(), user.getEmail(), user.getRole(), user.isAdmin());
        }
    }
}

package com.example.appsecverificationtarget.cors;

import com.example.appsecverificationtarget.domain.AppUser;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cors")
public class CorsAccountController {

    private final AppUserRepository appUserRepository;

    public CorsAccountController(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @GetMapping("/account")
    public ResponseEntity<AccountResponse> account(Authentication authentication) {
        return appUserRepository.findByUsername(authentication.getName())
                .map(AccountResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    public record AccountResponse(Long id, String username, String email, String role) {
        static AccountResponse from(AppUser user) {
            return new AccountResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole());
        }
    }
}

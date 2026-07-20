package com.example.appsecverificationtarget.authentication;

import com.example.appsecverificationtarget.domain.AppUser;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final LegacyJwtVerifier legacyJwtVerifier;
    private final HomegrownSessionService homegrownSessionService;
    private final SignedJwtService signedJwtService;

    public AuthController(
            LegacyJwtVerifier legacyJwtVerifier,
            HomegrownSessionService homegrownSessionService,
            SignedJwtService signedJwtService
    ) {
        this.legacyJwtVerifier = legacyJwtVerifier;
        this.homegrownSessionService = homegrownSessionService;
        this.signedJwtService = signedJwtService;
    }

    @GetMapping("/legacy-jwt/claims")
    public Map<String, Object> legacyJwt(@RequestParam String token) {
        return legacyJwtVerifier.readClaims(token);
    }

    @GetMapping("/homegrown-token")
    public Map<String, String> homegrownToken(@RequestParam Long userId) {
        return Map.of("token", homegrownSessionService.issueToken(userId));
    }

    @GetMapping("/legacy-session")
    public ResponseEntity<Map<String, Object>> legacySession(@RequestParam String token) {
        return homegrownSessionService.resolve(token)
                .map(this::sessionBody)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(401).body(Map.<String, Object>of("status", "not-found")));
    }

    @GetMapping("/signed-jwt/token")
    public Map<String, String> signedJwt(Authentication authentication) {
        return Map.of("token", signedJwtService.issue(authentication.getName(), authentication.getAuthorities()));
    }

    private Map<String, Object> sessionBody(AppUser user) {
        return Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "role", user.getRole(),
                "admin", user.isAdmin()
        );
    }
}

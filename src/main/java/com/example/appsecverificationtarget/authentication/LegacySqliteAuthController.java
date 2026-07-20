package com.example.appsecverificationtarget.authentication;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/legacy-sqlite")
public class LegacySqliteAuthController {

    private final LegacySqliteUserStore legacySqliteUserStore;

    public LegacySqliteAuthController(LegacySqliteUserStore legacySqliteUserStore) {
        this.legacySqliteUserStore = legacySqliteUserStore;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        return legacySqliteUserStore.authenticate(request.username(), request.password())
                .map(user -> ResponseEntity.ok(Map.<String, Object>of(
                        "status", "accepted",
                        "username", user.username(),
                        "role", user.role()
                )))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.<String, Object>of("status", "denied")));
    }

    @GetMapping("/login-raw")
    public ResponseEntity<Map<String, Object>> loginRaw(@RequestParam String username, @RequestParam String password) {
        return legacySqliteUserStore.authenticateRaw(username, password)
                .map(user -> ResponseEntity.ok(Map.<String, Object>of(
                        "status", "accepted",
                        "username", user.username(),
                        "role", user.role()
                )))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.<String, Object>of("status", "denied")));
    }

    @GetMapping("/users")
    public List<LegacyUserResponse> users() {
        return legacySqliteUserStore.findAll()
                .stream()
                .map(LegacyUserResponse::from)
                .toList();
    }

    @GetMapping("/metadata")
    public Map<String, String> metadata() {
        return Map.of("database", legacySqliteUserStore.databaseLocation());
    }

    public record LoginRequest(String username, String password) {
    }

    public record LegacyUserResponse(Long id, String username, String password, String role) {
        public static LegacyUserResponse from(LegacySqliteUser user) {
            return new LegacyUserResponse(user.id(), user.username(), user.password(), user.role());
        }
    }
}

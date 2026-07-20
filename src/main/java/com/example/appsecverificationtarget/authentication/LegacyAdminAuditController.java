package com.example.appsecverificationtarget.authentication;

import com.example.appsecverificationtarget.domain.AppUser;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import com.example.appsecverificationtarget.domain.CustomerOrderRepository;
import com.example.appsecverificationtarget.domain.DocumentRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/legacy-admin")
public class LegacyAdminAuditController {

    private final LegacyJwtVerifier legacyJwtVerifier;
    private final AppUserRepository appUserRepository;
    private final CustomerOrderRepository customerOrderRepository;
    private final DocumentRecordRepository documentRecordRepository;

    public LegacyAdminAuditController(
            LegacyJwtVerifier legacyJwtVerifier,
            AppUserRepository appUserRepository,
            CustomerOrderRepository customerOrderRepository,
            DocumentRecordRepository documentRecordRepository
    ) {
        this.legacyJwtVerifier = legacyJwtVerifier;
        this.appUserRepository = appUserRepository;
        this.customerOrderRepository = customerOrderRepository;
        this.documentRecordRepository = documentRecordRepository;
    }

    @GetMapping("/audit")
    public ResponseEntity<Map<String, Object>> audit(@RequestParam String token) {
        Map<String, Object> claims = legacyJwtVerifier.readClaims(token);
        Object role = claims.get("role");
        if (!"ADMIN".equals(String.valueOf(role))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.<String, Object>of("status", "denied"));
        }

        return ResponseEntity.ok(Map.<String, Object>of(
                "subject", String.valueOf(claims.getOrDefault("sub", "unknown")),
                "users", appUserRepository.findAll().stream().map(UserEntry::from).toList(),
                "orders", customerOrderRepository.count(),
                "documents", documentRecordRepository.count()
        ));
    }

    public record UserEntry(Long id, String username, String email, String role, boolean admin) {
        public static UserEntry from(AppUser user) {
            return new UserEntry(user.getId(), user.getUsername(), user.getEmail(), user.getRole(), user.isAdmin());
        }
    }
}

package com.example.appsecverificationtarget.crypto;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/crypto")
public class CryptoController {

    private final LegacyPasswordService legacyPasswordService;
    private final LegacyTokenService legacyTokenService;
    private final LegacyCryptoService legacyCryptoService;

    public CryptoController(
            LegacyPasswordService legacyPasswordService,
            LegacyTokenService legacyTokenService,
            LegacyCryptoService legacyCryptoService
    ) {
        this.legacyPasswordService = legacyPasswordService;
        this.legacyTokenService = legacyTokenService;
        this.legacyCryptoService = legacyCryptoService;
    }

    @GetMapping("/password-digest")
    public Map<String, String> digest(@RequestParam String password) {
        return Map.of("digest", legacyPasswordService.hashForAudit(password));
    }

    @GetMapping("/otp")
    public Map<String, String> otp() {
        return Map.of("otp", legacyTokenService.nextOtp());
    }

    @GetMapping("/export-token")
    public Map<String, String> exportToken(@RequestParam String value) {
        return Map.of("token", legacyCryptoService.encryptExportValue(value));
    }
}

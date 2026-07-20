package com.example.appsecverificationtarget.crypto;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/legacy-crypto")
public class CustomCryptoController {

    private final CustomCryptoService customCryptoService;
    private final VaultCredentialRepository vaultCredentialRepository;

    public CustomCryptoController(
            CustomCryptoService customCryptoService,
            VaultCredentialRepository vaultCredentialRepository
    ) {
        this.customCryptoService = customCryptoService;
        this.vaultCredentialRepository = vaultCredentialRepository;
    }

    @GetMapping("/token")
    public Map<String, String> token(@RequestParam String subject) {
        return Map.of(
                "subject", subject,
                "token", customCryptoService.issueToken(subject)
        );
    }

    @GetMapping("/whoami")
    public Map<String, String> whoami(@RequestParam String token) {
        return Map.of("subject", customCryptoService.subjectFromToken(token));
    }

    @GetMapping("/credentials")
    public List<Map<String, String>> credentials() {
        return vaultCredentialRepository.findAll().stream()
                .map(credential -> Map.of(
                        "username", credential.getUsername(),
                        "secret", credential.getSecret(),
                        "recovered", customCryptoService.recoverPassword(credential.getSecret())
                ))
                .toList();
    }
}

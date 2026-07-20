package com.example.appsecverificationtarget.authentication;

import com.example.appsecverificationtarget.domain.AppUser;
import com.example.appsecverificationtarget.domain.AppUserRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

@Service
public class HomegrownSessionService {

    private final AppUserRepository appUserRepository;

    public HomegrownSessionService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public String issueToken(Long userId) {
        return Base64.getEncoder().encodeToString(userId.toString().getBytes(StandardCharsets.UTF_8));
    }

    public Optional<AppUser> resolve(String token) {
        try {
            String decoded = new String(Base64.getDecoder().decode(token), StandardCharsets.UTF_8);
            return appUserRepository.findById(Long.parseLong(decoded));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }
}

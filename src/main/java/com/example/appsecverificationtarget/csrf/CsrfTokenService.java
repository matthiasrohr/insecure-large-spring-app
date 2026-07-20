package com.example.appsecverificationtarget.csrf;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;

@Service
public class CsrfTokenService {

    private static final String ATTRIBUTE = "csrfFormToken";
    private final SecureRandom random = new SecureRandom();

    public String issueToken(HttpSession session) {
        byte[] bytes = new byte[24];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        session.setAttribute(ATTRIBUTE, token);
        return token;
    }

    public String currentToken(HttpSession session) {
        Object value = session.getAttribute(ATTRIBUTE);
        return value == null ? null : value.toString();
    }
}

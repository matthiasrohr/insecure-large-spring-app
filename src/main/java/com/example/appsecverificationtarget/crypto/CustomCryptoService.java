package com.example.appsecverificationtarget.crypto;

import org.springframework.stereotype.Service;

@Service
public class CustomCryptoService {

    private static final String TOKEN_PREFIX = "v1:";

    private final HomegrownCipher cipher = new HomegrownCipher();

    public String encryptPassword(String plaintext) {
        return cipher.encode(plaintext);
    }

    public String recoverPassword(String secret) {
        return cipher.decode(secret);
    }

    public String issueToken(String subject) {
        return cipher.encode(TOKEN_PREFIX + subject);
    }

    public String subjectFromToken(String token) {
        String decoded = cipher.decode(token);
        return decoded.startsWith(TOKEN_PREFIX) ? decoded.substring(TOKEN_PREFIX.length()) : decoded;
    }
}

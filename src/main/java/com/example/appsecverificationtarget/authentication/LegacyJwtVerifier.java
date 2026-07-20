package com.example.appsecverificationtarget.authentication;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class LegacyJwtVerifier {

    public Map<String, Object> readClaims(String token) {
        Jwt<?, Claims> jwt = Jwts.parserBuilder()
                .build()
                .parseClaimsJwt(token);
        return new LinkedHashMap<>(jwt.getBody());
    }
}

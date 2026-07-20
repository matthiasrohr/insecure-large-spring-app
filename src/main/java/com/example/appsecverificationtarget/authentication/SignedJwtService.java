package com.example.appsecverificationtarget.authentication;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;

@Service
public class SignedJwtService {

    private final Key signingKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    public String issue(String username, Collection<? extends GrantedAuthority> authorities) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(username)
                .claim("roles", authorities.stream().map(GrantedAuthority::getAuthority).toList())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusSeconds(900)))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims verify(String token) {
        var parsed = Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token);
        String algorithm = parsed.getHeader().getAlgorithm();
        if (!SignatureAlgorithm.HS256.getValue().equals(algorithm)) {
            throw new JwtException("Unexpected token algorithm");
        }
        return parsed.getBody();
    }
}

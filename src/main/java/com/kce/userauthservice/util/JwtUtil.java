package com.kce.userauthservice.util;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    private static final String SECRET =
            "dumbledore-is-the-greatest-wizard-ever-12345";

    private static final long EXPIRATION = 1000 * 60 * 60; 

    private final Key secretKey =
            Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

  
    public String generateToken(String username, String email, String role ,  Long userId) {

        return Jwts.builder()
                .setSubject(username)                
                .claim("userId", userId)              
                .claim("email", email)               
                .claim("role", role)                
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

   
    public boolean validateJwtToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

   
    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

   
    public Long extractUserId(String token) {
        return getClaims(token).get("userId", Long.class);
    }

   
    public String extractEmail(String token) {
        return getClaims(token).get("email", String.class);
    }

    
    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

  
    protected Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}

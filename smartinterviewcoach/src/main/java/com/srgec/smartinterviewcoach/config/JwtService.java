package com.srgec.smartinterviewcoach.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class JwtService {
    
    @Value("${jwt.secret}")
    private String secretKey;
    
    @Value("${jwt.expiration}")
    private Long expiration;

    public String generateToken(String email) {
        try {
            String token = Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(Keys.hmacShaKeyFor(secretKey.getBytes()))
                .compact();
            System.out.println("✅ Token generated for: " + email);
            return token;
        } catch (Exception e) {
            System.err.println("❌ Failed to generate token: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to generate token: " + e.getMessage());
        }
    }

    public String extractEmail(String token) {
        try {
            String email = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secretKey.getBytes()))
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
            System.out.println("✅ Email extracted: " + email);
            return email;
        } catch (Exception e) {
            System.err.println("❌ Failed to extract email: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to extract email: " + e.getMessage());
        }
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secretKey.getBytes()))
                .build()
                .parseSignedClaims(token);
            System.out.println("✅ Token validated successfully");
            return true;
        } catch (Exception e) {
            System.err.println("❌ Token validation failed: " + e.getMessage());
            return false;
        }
    }
}
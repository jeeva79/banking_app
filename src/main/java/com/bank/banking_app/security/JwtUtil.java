package com.bank.banking_app.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    // Must be at least 256 bits (32 characters) for HS256
    private static final String SECRET =
            "BankingAppSecretKeyForJWTToken2024VeryLongSecretKey12345";

    // Token valid for 24 hours
    private static final long EXPIRATION_TIME =
            24 * 60 * 60 * 1000L;

    // =============================================
    // GET SIGNING KEY
    // =============================================
    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(
                java.util.Base64.getEncoder()
                        .encodeToString(SECRET.getBytes())
        );
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // =============================================
    // GENERATE TOKEN
    // =============================================
    public String generateToken(String username, String role) {

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(
                        new Date(System.currentTimeMillis() + EXPIRATION_TIME)
                )
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // =============================================
    // EXTRACT USERNAME FROM TOKEN
    // =============================================
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // =============================================
    // EXTRACT ROLE FROM TOKEN
    // =============================================
    public String extractRole(String token) {
        return (String) extractAllClaims(token).get("role");
    }

    // =============================================
    // CHECK TOKEN EXPIRED
    // =============================================
    public boolean isTokenExpired(String token) {
        return extractAllClaims(token)
                .getExpiration()
                .before(new Date());
    }

    // =============================================
    // VALIDATE TOKEN
    // =============================================
    public boolean validateToken(String token, String username) {
        String extractedUsername = extractUsername(token);
        return extractedUsername.equals(username)
                && !isTokenExpired(token);
    }

    // =============================================
    // EXTRACT ALL CLAIMS (private)
    // =============================================
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
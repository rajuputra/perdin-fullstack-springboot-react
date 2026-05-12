package com.dermawan.Perdin.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtils {

    // Kunci rahasia (minimal 256-bit).
    private final String jwtSecret = "AkhdaniPerdinTestSecretKeyYangPanjangBangetBiarAman12345";

    // Masa berlaku token (contoh: 24 Jam)
    private final int jwtExpirationMs = 86400000;

    // JJWT 0.12.x merekomendasikan penggunaan SecretKey secara langsung
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    public String generateJwtToken(Authentication authentication) {
        var userPrincipal = (UserDetailsImpl) authentication.getPrincipal();

        var now = new Date();
        var expiryDate = new Date(now.getTime() + jwtExpirationMs);

        // API baru JJWT: subject(), issuedAt(), expiration(), signWith()
        return Jwts.builder()
                .subject(userPrincipal.getUsername())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    public String getUserNameFromJwtToken(String token) {
        // API baru JJWT: parser(), verifyWith(), getPayload()
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean validateJwtToken(String authToken) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(authToken);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // Menangkap semua error JWT (Expired, Malformed, dll) dalam satu parent exception
            System.err.println("Invalid JWT Token: " + e.getMessage());
        }
        return false;
    }
}
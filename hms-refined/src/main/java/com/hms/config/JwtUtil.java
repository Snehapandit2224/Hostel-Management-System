package com.hms.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * JWT utility — generates, validates, and parses JWT tokens.
 * Reads secret and expiry from AppConfig (Singleton).
 *
 * Spring @Component makes this a Singleton too — shared across
 * JwtAuthFilter and AuthService.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtUtil {

    private final AppConfig appConfig;

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(appConfig.getJwtSecret().getBytes());
    }

    /** Generate a signed JWT for the given username. */
    public String generateToken(String username, String role) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + appConfig.getJwtExpirationMs()))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /** Extract username (subject) from token. */
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    /** Extract role claim from token. */
    public String extractRole(String token) {
        return (String) parseClaims(token).get("role");
    }

    /** Validate token against a UserDetails principal. */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            String username = extractUsername(token);
            return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (JwtException e) {
            log.warn("[JWT] Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    private boolean isTokenExpired(String token) {
        return parseClaims(token).getExpiration().before(new Date());
    }

    private Claims parseClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}

// src/main/java/com/example/bank/config/JwtTokenProvider.java
package com.example.bank.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.access.expiration}")
    private long accessExpirationMs;

    @Value("${jwt.refresh.expiration}")
    private long refreshExpirationMs;

    private SecretKey key;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    // Генерация Access Token
    public String generateAccessToken(String username, Long userId, List<String> roles) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(accessExpirationMs);

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("roles", roles);

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(key)
                .compact();
    }

    // Генерация Refresh Token
    public String generateRefreshToken(Long userId, String sessionId) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(refreshExpirationMs);

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("sessionId", sessionId);

        return Jwts.builder()
                .claims(claims)
                .subject(userId.toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(key)
                .compact();
    }

    // Валидация токена
    public boolean validateToken(String token) {
        try {
            parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Парсинг claims (без валидации срока действия — важно для refresh!)
    public Claims parseClaims(String token) {
        return parseClaimsJws(token).getPayload();
    }

    private Jws<Claims> parseClaimsJws(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token);
    }

    // Извлечение username из access token
    public String getUsernameFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    // Извлечение userId из любого токена
    public Long getUserIdFromToken(String token) {
        String userIdStr = parseClaims(token).get("userId", String.class);
        return Long.parseLong(userIdStr);
    }

    // Извлечение sessionId из refresh token
    public String getSessionIdFromRefreshToken(String token) {
        return parseClaims(token).get("sessionId", String.class);
    }

    // Извлечение токена из заголовка Authorization
    public String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7).trim();
        }
        return null;
    }
}
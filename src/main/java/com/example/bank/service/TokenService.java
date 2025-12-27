// src/main/java/com/example/bank/service/TokenService.java
package com.example.bank.service;

import com.example.bank.config.JwtTokenProvider;
import com.example.bank.model.SessionStatus;
import com.example.bank.model.User;
import com.example.bank.model.UserSession;
import com.example.bank.repository.UserSessionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserSessionRepository userSessionRepository;

    /**
     * Генерирует пару токенов при логине.
     * ВАЖНО: сначала создаём объект сессии, НО НЕ сохраняем в БД.
     * Затем генерируем токены (в refresh-токен можно передать временный ID, например, user.getId() + timestamp),
     * и только потом сохраняем сессию с уже заполненными токенами.
     */
    @Transactional
    public Map<String, String> generateTokenPair(User user) {
        // 1. Генерируем токены до сохранения сессии в БД
        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getUsername(),
                user.getId(),
                List.of(user.getRole())
        );

        // Для refresh-токена нам нужен уникальный идентификатор сессии.
        // Так как сессия ещё не сохранена — используем временную уникальную строку.
        // Вариант 1 (надежный и простой):
        String sessionId = java.util.UUID.randomUUID().toString();

        // Вариант 2 (если хотите использовать user.id + timestamp — тоже OK):
        // String sessionId = user.getId() + "_" + System.currentTimeMillis();

        String refreshToken = jwtTokenProvider.generateRefreshToken(
                user.getId(),
                sessionId
        );

        // 2. Теперь создаём сессию и сразу заполняем токены
        UserSession session = UserSession.builder()
                .user(user)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .status(SessionStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusDays(7))
                .lastActivity(LocalDateTime.now())
                .build();

        // 3. Сохраняем — и в БД сразу попадают НЕ-NULL значения
        session = userSessionRepository.save(session);

        // ✅ Гарантируем, что в ответе возвращаются именно те токены, что записаны в БД
        return Map.of(
                "access_token", session.getAccessToken(),
                "refresh_token", session.getRefreshToken()
        );
    }

    @Transactional
    public Map<String, String> refreshTokens(String refreshToken) {
        // Валидация
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new RuntimeException("Invalid refresh token");
        }

        // Ищем сессию по refreshToken (он уникален и NOT NULL)
        UserSession oldSession = userSessionRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        if (oldSession.getStatus() != SessionStatus.ACTIVE) {
            throw new RuntimeException("Session is not active");
        }

        // Деактивируем старую
        oldSession.setStatus(SessionStatus.EXPIRED);
        userSessionRepository.save(oldSession);

        User user = oldSession.getUser();

        // Генерируем новые токены (аналогично login)
        String newAccessToken = jwtTokenProvider.generateAccessToken(
                user.getUsername(),
                user.getId(),
                List.of(user.getRole())
        );
        String newSessionId = java.util.UUID.randomUUID().toString();
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(
                user.getId(),
                newSessionId
        );

        // Создаём и сохраняем новую сессию
        UserSession newSession = UserSession.builder()
                .user(user)
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .status(SessionStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusDays(7))
                .lastActivity(LocalDateTime.now())
                .build();

        newSession = userSessionRepository.save(newSession);

        return Map.of(
                "access_token", newSession.getAccessToken(),
                "refresh_token", newSession.getRefreshToken()
        );
    }

    @Transactional
    public void invalidateSession(String refreshToken) {
        UserSession session = userSessionRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        session.setStatus(SessionStatus.REVOKED);
        userSessionRepository.save(session);
    }
}
// src/main/java/com/example/bank/controller/AuthController.java
package com.example.bank.controller;

import com.example.bank.dto.LoginRequest;
import com.example.bank.dto.RegisterRequest;
import com.example.bank.dto.TokenResponse;
import com.example.bank.model.User;
import com.example.bank.service.AuthService;
import com.example.bank.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private TokenService tokenService;

    /**
     * ✅ POST /auth/login — возвращает access_token и refresh_token
     */
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        // 1. Аутентификация → получаем Authentication (не используется напрямую)
        authService.authenticate(loginRequest.getUsername(), loginRequest.getPassword());

        // 2. Получаем пользователя
        Optional<User> userOpt = authService.findUserByUsername(loginRequest.getUsername());
        User user = userOpt.orElseThrow(() -> new RuntimeException("User not found"));

        // 3. Генерируем токены
        Map<String, String> tokens = tokenService.generateTokenPair(user);

        // 4. Возвращаем ответ
        TokenResponse response = TokenResponse.builder()
                .accessToken(tokens.get("access_token"))
                .refreshToken(tokens.get("refresh_token"))
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * ✅ POST /auth/refresh — обновляет токены по refresh_token
     * Важно: refresh_token передаётся в теле JSON, а не как @RequestParam!
     */
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        Map<String, String> tokens = tokenService.refreshTokens(request.getRefreshToken());

        TokenResponse response = TokenResponse.builder()
                .accessToken(tokens.get("access_token"))
                .refreshToken(tokens.get("refresh_token"))
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * ✅ POST /auth/logout — инвалидирует сессию по refresh_token
     */
    @PostMapping("/logout")
    public ResponseEntity<String> logout(@Valid @RequestBody RefreshRequest request) {
        tokenService.invalidateSession(request.getRefreshToken());
        return ResponseEntity.ok("Logged out successfully");
    }

    /**
     * ✅ POST /auth/register — регистрация нового пользователя
     */
    @PostMapping("/register")
    public ResponseEntity<User> register(@Valid @RequestBody RegisterRequest request) {
        User user = authService.register(request);
        return ResponseEntity.ok(user);
    }

    // Вложенный DTO для refresh и logout (чтобы избежать 400/404)
    public static class RefreshRequest {
        private String refreshToken;

        public String getRefreshToken() {
            return refreshToken;
        }

        public void setRefreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
        }
    }
}
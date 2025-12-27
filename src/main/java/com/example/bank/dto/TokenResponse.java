// src/main/java/com/example/bank/dto/TokenResponse.java
package com.example.bank.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponse {
    private String accessToken;
    private String refreshToken;
}
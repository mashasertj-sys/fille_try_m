package com.example.bank.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class CardDto {
    private Long id;
    private Long accountId;
    private String cardNumber;
    private String holderName;
    private String cvv; // ← добавьте это поле!
    private LocalDate expiryDate;
    private boolean active;
}
package com.example.bank.model;

import jakarta.persistence.*;
import lombok.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * Банковская карта.
 * Привязана к одному счёту.
 */
@Entity
@Table(name = "cards")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Pattern(regexp = "\\d{16}", message = "Номер карты — 16 цифр")
    @Column(unique = true, nullable = false)
    private String cardNumber; // "4276123456789012"

    @PastOrPresent
    @Column(nullable = false)
    private LocalDate issueDate;

    @Future
    @Column(nullable = false)
    private LocalDate expiryDate;

    // Связь: карта → один счёт (один к одному)
    @OneToOne
    @JoinColumn(name = "account_id", nullable = false, unique = true)
    @ToString.Exclude
    private Account account;

    // Валидация срока действия
    @PrePersist
    @PreUpdate
    private void validateExpiryDate() {
        if (expiryDate.isBefore(issueDate.plusYears(1))) {
            throw new IllegalArgumentException("Срок действия должен быть минимум 1 год");
        }
    }
}
package com.example.bank.model;

import jakarta.persistence.*;
import lombok.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Банковский счёт.
 * Принадлежит одному клиенту.
 * Может быть привязан к одной карте.
 * Участвует в транзакциях (исходящих и входящих).
 */
@Entity
@Table(name = "accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    public enum Type {
        DEBIT, CREDIT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true, nullable = false, length = 20)
    private String accountNumber; // например: "RU793847562910384756"

    @NotNull
    @DecimalMin(value = "0.00", message = "Баланс не может быть отрицательным при создании")
    private BigDecimal balance = BigDecimal.ZERO;

    @NotNull
    @Enumerated(EnumType.STRING)
    private Type type = Type.DEBIT;

    // Связь: счёт → один клиент (многие к одному)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    @ToString.Exclude
    private Client client;

    // Связь: один счёт → одна карта (опционально)
    @OneToOne(mappedBy = "account", cascade = CascadeType.ALL)
    @ToString.Exclude
    private Card card;

    // Исходящие транзакции (от этого счёта)
    @OneToMany(mappedBy = "fromAccount", fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<Transaction> outgoingTransactions = new ArrayList<>();

    // Входящие транзакции (на этот счёт)
    @OneToMany(mappedBy = "toAccount", fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<Transaction> incomingTransactions = new ArrayList<>();

    // === Бизнес-логика ===

    /**
     * Снятие средств.
     * Для дебетовых счетов: запрещено уходить в минус.
     */
    public void withdraw(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
        if (type == Type.DEBIT && balance.compareTo(amount) < 0) {
            throw new IllegalStateException("Недостаточно средств на дебетовом счёте");
        }
        balance = balance.subtract(amount);
    }

    /**
     * Пополнение счёта.
     */
    public void deposit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
        balance = balance.add(amount);
    }

    /**
     * Проверка: принадлежит ли счёт клиенту?
     */
    public boolean belongsTo(Client client) {
        return this.client != null && this.client.equals(client);
    }
}
// src/main/java/com/example/bank/dto/TransactionCreateRequest.java
package com.example.bank.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO для создания и ЧАСТИЧНОГО обновления транзакции.
 * Поддерживает:
 *   - POST /api/transactions — все обязательные поля
 *   - PUT  /api/transactions/{id} — можно передавать только изменяемые поля (остальные null)
 *
 * ВАЖНО: в PUT-запросе контроллер/сервис должен проверять != null перед set.
 */
public class TransactionCreateRequest {

    // 🔹 Обязательно для POST, опционально для PUT
    private Long fromAccountId;

    private Long toAccountId;

    private BigDecimal amount;

    @Size(min = 3, max = 3, message = "Код валюты должен быть длиной 3 символа (например, RUB, USD, EUR)")
    private String currency = "RUB";

    private String description;

    // 🔹 Критически важно: добавляем поле status, которого раньше не было!
    private String status;

    // === Геттеры и сеттеры ===

    public Long getFromAccountId() {
        return fromAccountId;
    }

    public void setFromAccountId(Long fromAccountId) {
        this.fromAccountId = fromAccountId;
    }

    public Long getToAccountId() {
        return toAccountId;
    }

    public void setToAccountId(Long toAccountId) {
        this.toAccountId = toAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency != null ? currency.toUpperCase() : null;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // ✅ НОВОЕ поле — теперь оно есть!
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // === Валидация для POST отдельно (через сервис или контроллер) ===
    // ⚠️ Аннотации @NotNull убраны из полей, потому что при PUT они могут быть null.
    // Вместо этого, в createTransaction() делай проверку вручную.

    public void validateForCreate() {
        if (fromAccountId == null || fromAccountId <= 0) {
            throw new IllegalArgumentException("fromAccountId обязателен и должен быть > 0");
        }
        if (toAccountId == null || toAccountId <= 0) {
            throw new IllegalArgumentException("toAccountId обязателен и должен быть > 0");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount обязателен и должен быть > 0");
        }
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("status обязателен при создании");
        }
    }

    @Override
    public String toString() {
        return "TransactionCreateRequest{" +
                "fromAccountId=" + fromAccountId +
                ", toAccountId=" + toAccountId +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", description='" + description + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
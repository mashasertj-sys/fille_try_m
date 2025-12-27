// src/main/java/com/example/bank/dto/TransferRequest.java
package com.example.bank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequest {

    @NotNull(message = "ID счёта отправителя обязателен")
    private Long fromAccountId;

    @NotNull(message = "ID счёта получателя обязателен")
    private Long toAccountId;

    @NotNull(message = "Сумма перевода обязательна")
    @DecimalMin(value = "0.01", message = "Сумма должна быть больше 0")
    private BigDecimal amount;

    private String currency = "RUB";

    private String description;
}
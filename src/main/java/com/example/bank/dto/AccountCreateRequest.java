package com.example.bank.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

import lombok.Data;

@Data
public class AccountCreateRequest {

    @NotNull(message = "clientId is required")
    private Long clientId;

    @NotBlank(message = "accountNumber is required")
    @Pattern(
            regexp = "^[A-Z]{2}\\d{20}$",
            message = "accountNumber must be 2 uppercase letters followed by 20 digits (e.g. RU000000000000000001)"
    )
    private String accountNumber;

    @NotNull(message = "balance is required")
    @DecimalMin(value = "0.00", inclusive = true, message = "balance cannot be negative")
    private BigDecimal balance;

    @NotBlank(message = "currency is required")
    @Pattern(
            regexp = "^[A-Z]{3}$",
            message = "currency must be 3 uppercase letters (e.g. RUB, USD, EUR)"
    )
    private String currency;

    // Optional field: если не указан — по умолчанию true в сервисе
    private Boolean isActive;
}
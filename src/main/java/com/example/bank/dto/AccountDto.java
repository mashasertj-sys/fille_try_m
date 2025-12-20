package com.example.bank.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AccountDto {
    private Long id;
    private Long clientId;
    private String accountNumber;
    private BigDecimal balance;
    private String currency;
    private boolean isActive;
}
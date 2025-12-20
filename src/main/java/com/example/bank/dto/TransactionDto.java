package com.example.bank.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransactionDto {
    private Long id;
    private Long fromAccountId;
    private Long toAccountId;
    private BigDecimal amount;
    private String currency;
    private String description;
    private String status;
}
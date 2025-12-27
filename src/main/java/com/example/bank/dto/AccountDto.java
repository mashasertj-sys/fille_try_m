package com.example.bank.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountDto {
    private Long id;
    private Long clientId;
    private String accountNumber;
    private String currency;
    private BigDecimal balance;
    private Boolean active;
}
package com.example.bank.service;

import com.example.bank.model.Transaction;
import com.example.bank.dto.TransactionCreateRequest;
import java.math.BigDecimal; // ← ДОБАВИЛИ ИМПОРТ

public interface TransactionService {
    Transaction createTransaction(Long fromAccountId, Long toAccountId, BigDecimal amount, String currency, String description);
    Transaction findById(Long id);
    Transaction updateTransaction(Long id, TransactionCreateRequest dto);
    void deleteTransaction(Long id);
}
// src/main/java/com/example/bank/service/TransactionService.java
package com.example.bank.service;

import com.example.bank.model.Transaction;
import com.example.bank.dto.TransactionCreateRequest;
import com.example.bank.dto.TransferRequest;

import java.math.BigDecimal;
import java.util.List;

/**
 * Сервис для работы с транзакциями.
 * Обеспечивает CRUD и бизнес-логику (переводы и др.)
 */
public interface TransactionService {

    Transaction createTransaction(
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount,
            String currency,
            String description,
            String status
    );

    Transaction findById(Long id);

    Transaction updateTransaction(Long id, TransactionCreateRequest dto);

    void deleteTransaction(Long id);

    Transaction transfer(
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount,
            String currency,
            String description
    );

    // 🔹 ДОБАВЬ ЭТУ СТРОКУ:
    List<Transaction> findAll();
}
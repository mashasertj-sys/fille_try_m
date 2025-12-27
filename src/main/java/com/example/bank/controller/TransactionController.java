// src/main/java/com/example/bank/controller/TransactionController.java
package com.example.bank.controller;

import com.example.bank.model.Transaction;
import com.example.bank.dto.TransactionCreateRequest;
import com.example.bank.dto.TransferRequest;
import com.example.bank.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List; // ← ЭТА СТРОКА ОБЯЗАТЕЛЬНА

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @PostMapping
    public ResponseEntity<Transaction> createTransaction(@Valid @RequestBody TransactionCreateRequest request) {
        if (request.getStatus() == null || request.getStatus().isBlank()) {
            throw new IllegalArgumentException("Поле 'status' обязательно при создании транзакции");
        }

        Transaction tx = transactionService.createTransaction(
                request.getFromAccountId(),
                request.getToAccountId(),
                request.getAmount(),
                request.getCurrency(),
                request.getDescription(),
                request.getStatus()
        );
        return ResponseEntity.status(201).body(tx);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getTransaction(@PathVariable Long id) {
        try {
            Transaction tx = transactionService.findById(id);
            return ResponseEntity.ok(tx);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build(); // ← возвращает 404, а не 500
        }
    }

    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        List<Transaction> transactions = transactionService.findAll();
        return ResponseEntity.ok(transactions);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Transaction> updateTransaction(@PathVariable Long id,
                                                         @Valid @RequestBody TransactionCreateRequest request) {
        Transaction updated = transactionService.updateTransaction(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transfer(@Valid @RequestBody TransferRequest request) {
        Transaction tx = transactionService.transfer(
                request.getFromAccountId(),
                request.getToAccountId(),
                request.getAmount(),
                request.getCurrency(),
                request.getDescription()
        );
        return ResponseEntity.ok(tx);
    }
}
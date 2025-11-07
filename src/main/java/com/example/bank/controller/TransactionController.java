package com.example.bank.controller;

import com.example.bank.model.Transaction;
import com.example.bank.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST-контроллер для транзакций.
 * Базовый путь: /api/transactions
 * Основной метод: перевод средств.
 */
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    // POST /api/transactions/transfer
    // ?fromAccountId=1&toAccountId=2&amount=100
    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transfer(
            @RequestParam Long fromAccountId,
            @RequestParam Long toAccountId,
            @RequestParam BigDecimal amount) {

        Transaction tx = transactionService.transfer(fromAccountId, toAccountId, amount);
        return ResponseEntity.status(HttpStatus.CREATED).body(tx);
    }

    // GET /api/transactions — все транзакции
    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.findAll());
    }

    // GET /api/transactions/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getTransactionById(@PathVariable Long id) {
        return transactionService.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Транзакция не найдена"
                ));
    }

    // GET /api/transactions/account/{accountId} — история по счёту
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<Transaction>> getTransactionsByAccount(@PathVariable Long accountId) {
        List<Transaction> txs = transactionService.findTransactionsByAccountId(accountId);
        return ResponseEntity.ok(txs);
    }

    // GET /api/transactions/from/{accountId} — исходящие
    @GetMapping("/from/{accountId}")
    public ResponseEntity<List<Transaction>> getOutgoingTransactions(@PathVariable Long accountId) {
        return ResponseEntity.ok(transactionService.findOutgoingTransactions(accountId));
    }

    // GET /api/transactions/to/{accountId} — входящие
    @GetMapping("/to/{accountId}")
    public ResponseEntity<List<Transaction>> getIncomingTransactions(@PathVariable Long accountId) {
        return ResponseEntity.ok(transactionService.findIncomingTransactions(accountId));
    }
}
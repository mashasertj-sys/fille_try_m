package com.example.bank.controller;

import com.example.bank.model.Account;
import com.example.bank.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST-контроллер для банковских счетов.
 * Базовый путь: /api/accounts
 * Особенность: счёт создаётся ТОЛЬКО для существующего клиента.
 */
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    // POST /api/accounts?clientId=1 — создать счёт для клиента
    @PostMapping
    public ResponseEntity<Account> createAccount(
            @RequestParam Long clientId,
            @Valid @RequestBody Account account) {

        Account saved = accountService.createAccountForClient(clientId, account);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // GET /api/accounts — все счета
    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        return ResponseEntity.ok(accountService.findAll());
    }

    // GET /api/accounts/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Account> getAccountById(@PathVariable Long id) {
        return accountService.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Счёт не найден"
                ));
    }

    // PUT /api/accounts/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Account> updateAccount(
            @PathVariable Long id,
            @Valid @RequestBody Account accountUpdate) {

        Account updated = accountService.update(id, accountUpdate);
        return ResponseEntity.ok(updated);
    }

    // DELETE /api/accounts/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        accountService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // === Дополнительные эндпоинты ===

    // GET /api/accounts/client/{clientId} — счета клиента
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Account>> getAccountsByClient(@PathVariable Long clientId) {
        List<Account> accounts = accountService.findAccountsByClientId(clientId);
        return ResponseEntity.ok(accounts);
    }

    // POST /api/accounts/{id}/deposit?amount=100 — пополнить счёт
    @PostMapping("/{id}/deposit")
    public ResponseEntity<Account> deposit(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {

        Account updated = accountService.deposit(id, amount);
        return ResponseEntity.ok(updated);
    }

    // POST /api/accounts/{id}/withdraw?amount=50 — снять средства
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<Account> withdraw(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {

        Account updated = accountService.withdraw(id, amount);
        return ResponseEntity.ok(updated);
    }
}
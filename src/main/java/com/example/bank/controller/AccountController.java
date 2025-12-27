package com.example.bank.controller;

import com.example.bank.model.Account;
import com.example.bank.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    // GET /api/accounts → список всех счетов
    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        List<Account> accounts = accountService.findAll();
        return ResponseEntity.ok(accounts);
    }

    // GET /api/accounts/{id} → счёт по ID
    @GetMapping("/{id}")
    public ResponseEntity<Account> getAccountById(@PathVariable Long id) {
        Account account = accountService.findById(id);
        return ResponseEntity.ok(account);
    }

    // POST /api/accounts → создать счёт
    @PostMapping
    public ResponseEntity<Account> createAccount(@RequestBody Account account) {
        Account saved = accountService.create(account);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /api/accounts/{id} → обновить счёт
    @PutMapping("/{id}")
    public ResponseEntity<Account> updateAccount(
            @PathVariable Long id,
            @RequestBody Account accountDetails) {
        Account updated = accountService.update(id, accountDetails);
        return ResponseEntity.ok(updated);
    }

    // DELETE /api/accounts/{id} → деактивировать счёт
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        accountService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    // GET /api/accounts/client/{clientId} → счета клиента
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Account>> getAccountsByClientId(@PathVariable Long clientId) {
        List<Account> accounts = accountService.findByClientId(clientId);
        return ResponseEntity.ok(accounts);
    }
}
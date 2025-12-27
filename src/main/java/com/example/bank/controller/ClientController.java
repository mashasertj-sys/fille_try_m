package com.example.bank.controller;

import com.example.bank.service.AccountService; // ← ДОБАВЬ ЭТУ СТРОКУ
import com.example.bank.model.Account;
import com.example.bank.model.Client;
import com.example.bank.dto.ClientCreateRequest;
import com.example.bank.service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    @Autowired
    private ClientService clientService;

    @PostMapping
    public ResponseEntity<Client> createClient(@RequestBody ClientCreateRequest request) {
        Client client = clientService.createClient(request);
        return ResponseEntity.status(201).body(client);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Client> getClient(@PathVariable Long id) {
        Client client = clientService.findById(id);
        return ResponseEntity.ok(client);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Client> updateClient(@PathVariable Long id, @RequestBody ClientCreateRequest request) {
        Client updated = clientService.updateClient(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        clientService.deleteClient(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<Client>> getAllClients() {
        List<Client> clients = clientService.findAll();
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/{id}/accounts")
    public ResponseEntity<List<Account>> getAccountsByClient(@PathVariable Long id) {
        List<Account> accounts = accountService.findByClientId(id);
        return ResponseEntity.ok(accounts);
    }

    @Autowired
    private AccountService accountService;

    @GetMapping("/{id}/report")
    public ResponseEntity<?> getClientReport(@PathVariable Long id) {
        Client client = clientService.findById(id);
        List<Account> accounts = accountService.findByClientId(id);
        return ResponseEntity.ok(Map.of(
                "client", client.getName(),
                "totalAccounts", accounts.size(),
                "accounts", accounts
        ));
    }
}
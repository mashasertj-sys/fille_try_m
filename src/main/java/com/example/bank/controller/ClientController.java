package com.example.bank.controller;

import com.example.bank.model.Client;
import com.example.bank.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * REST-контроллер для управления клиентами банка.
 * Базовый путь: /api/clients
 */
@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor  // → создаёт конструктор для final-полей (ClientService)
public class ClientController {

    private final ClientService clientService;

    // POST /api/clients — создать клиента
    @PostMapping
    public ResponseEntity<Client> createClient(@Valid @RequestBody Client client) {
        Client saved = clientService.save(client);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // GET /api/clients — получить всех клиентов
    @GetMapping
    public ResponseEntity<List<Client>> getAllClients() {
        List<Client> clients = clientService.findAll();
        return ResponseEntity.ok(clients);
    }

    // GET /api/clients/{id} — получить клиента по ID
    @GetMapping("/{id}")
    public ResponseEntity<Client> getClientById(@PathVariable Long id) {
        return clientService.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Клиент с ID " + id + " не найден"
                ));
    }

    // PUT /api/clients/{id} — обновить клиента
    @PutMapping("/{id}")
    public ResponseEntity<Client> updateClient(
            @PathVariable Long id,
            @Valid @RequestBody Client clientUpdate) {

        Client updated = clientService.update(id, clientUpdate);
        return ResponseEntity.ok(updated);
    }

    // DELETE /api/clients/{id} — удалить клиента
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        clientService.deleteById(id);
        return ResponseEntity.noContent().build();  // HTTP 204
    }
}
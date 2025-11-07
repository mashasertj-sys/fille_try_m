package com.example.bank.controller;

import com.example.bank.model.Card;
import com.example.bank.service.CardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * REST-контроллер для банковских карт.
 * Базовый путь: /api/cards
 * Карта всегда привязана к счёту.
 */
@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    // POST /api/cards?accountId=1 — привязать карту к счёту
    @PostMapping
    public ResponseEntity<Card> createCard(
            @RequestParam Long accountId,
            @Valid @RequestBody Card card) {

        Card saved = cardService.createCardForAccount(accountId, card);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // GET /api/cards
    @GetMapping
    public ResponseEntity<List<Card>> getAllCards() {
        return ResponseEntity.ok(cardService.findAll());
    }

    // GET /api/cards/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Card> getCardById(@PathVariable Long id) {
        return cardService.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Карта не найдена"
                ));
    }

    // PUT /api/cards/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Card> updateCard(
            @PathVariable Long id,
            @Valid @RequestBody Card cardUpdate) {

        Card updated = cardService.update(id, cardUpdate);
        return ResponseEntity.ok(updated);
    }

    // DELETE /api/cards/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
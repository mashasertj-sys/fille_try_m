package com.example.bank.controller;

import com.example.bank.model.Card;
import com.example.bank.dto.CardCreateRequest;
import com.example.bank.service.CardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    @Autowired
    private CardService cardService;

    @PostMapping
    public ResponseEntity<Card> createCard(@RequestBody CardCreateRequest dto) {
        Card card = new Card();
        card.setCardNumber(dto.getCardNumber());
        card.setHolderName(dto.getHolderName());
        card.setCvv(dto.getCvv());
        card.setActive(dto.isActive());
        Card saved = cardService.createCard(card);
        return ResponseEntity.status(201).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Card> getCard(@PathVariable Long id) {
        Card card = cardService.findById(id);
        return ResponseEntity.ok(card);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Card> updateCard(@PathVariable Long id, @RequestBody CardCreateRequest dto) {
        Card updated = cardService.updateCard(id, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }
}
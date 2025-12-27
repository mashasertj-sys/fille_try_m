package com.example.bank.controller;

import java.util.List;
import com.example.bank.model.Card;
import com.example.bank.model.Account;
import com.example.bank.dto.CardCreateRequest;
import com.example.bank.service.CardService;
import com.example.bank.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    @Autowired
    private CardService cardService;

    @Autowired
    private AccountService accountService;

    @PostMapping
    public ResponseEntity<Card> createCard(@RequestBody CardCreateRequest dto) {
        Account account = accountService.findById(dto.getAccountId());
        if (account == null) {
            throw new RuntimeException("Счёт не найден");
        }

        Card card = new Card();
        card.setAccount(account);
        card.setCardNumber(dto.getCardNumber());
        card.setHolderName(dto.getHolderName());
        card.setCvv(dto.getCvv());
        card.setExpiryDate(dto.getExpiryDate());
        card.setActive(dto.isActive());
        card.setCreatedAt(LocalDateTime.now());

        Card saved = cardService.createCard(card);
        return ResponseEntity.status(201).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<Card>> getAllCards() {
        List<Card> cards = cardService.findAll();
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Card> getCard(@PathVariable Long id) {
        Card card = cardService.findById(id);
        if (card == null) throw new RuntimeException("Карта не найдена");
        return ResponseEntity.ok(card);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Card> updateCard(@PathVariable Long id, @RequestBody CardCreateRequest dto) {
        Card card = cardService.findById(id);
        if (card == null) throw new RuntimeException("Карта не найдена");

        if (!card.getCardNumber().equals(dto.getCardNumber())) {
            throw new RuntimeException("Нельзя изменять номер карты после создания");
        }

        card.setHolderName(dto.getHolderName());
        card.setCvv(dto.getCvv());
        card.setExpiryDate(dto.getExpiryDate());
        card.setActive(dto.isActive());

        Card updated = cardService.updateCard(id, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }
}
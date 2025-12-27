package com.example.bank.service;

import java.util.List;
import com.example.bank.model.Card;
import com.example.bank.dto.CardCreateRequest;

public interface CardService {
    Card createCard(Card card);
    Card findById(Long id);
    Card updateCard(Long id, CardCreateRequest dto);
    void deleteCard(Long id);
    List<Card> findAll();
}
package com.example.bank.service;

import com.example.bank.model.Card;
import com.example.bank.dto.CardCreateRequest;
import com.example.bank.repository.CardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CardServiceImpl implements CardService {

    @Autowired
    private CardRepository cardRepository;

    @Override
    public Card createCard(Card card) {
        return cardRepository.save(card);
    }

    @Override
    public Card findById(Long id) {
        return cardRepository.findById(id).orElse(null);
    }

    @Override
    public Card updateCard(Long id, CardCreateRequest dto) {
        Card card = findById(id);
        if (card == null) {
            throw new RuntimeException("Карта не найдена");
        }

        card.setCardNumber(dto.getCardNumber());
        card.setHolderName(dto.getHolderName());
        card.setCvv(dto.getCvv());
        card.setActive(dto.isActive());

        return cardRepository.save(card);
    }

    @Override
    public void deleteCard(Long id) {
        cardRepository.deleteById(id);
    }
}
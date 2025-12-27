package com.example.bank.service;

import java.util.List;
import com.example.bank.model.Card;
import com.example.bank.dto.CardCreateRequest;
import com.example.bank.repository.CardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class CardServiceImpl implements CardService {

    @Autowired
    private CardRepository cardRepository;

    @Override
    public Card createCard(Card card) {
        // Защита от null в обязательных полях
        if (card.getExpiryDate() == null) {
            throw new RuntimeException("Поле expiryDate не может быть null");
        }
        if (card.getCardNumber() == null || card.getCardNumber().trim().isEmpty()) {
            throw new RuntimeException("Номер карты обязателен");
        }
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
            throw new RuntimeException("Карта с ID " + id + " не найдена");
        }

        // 🔐 ЗАПРЕЩАЕМ ИЗМЕНЯТЬ cardNumber — это главная причина ваших ошибок
        if (!card.getCardNumber().equals(dto.getCardNumber())) {
            throw new RuntimeException("Нельзя изменять номер карты после создания. Текущий номер: " + card.getCardNumber());
        }

        // Обновляем ТОЛЬКО разрешённые поля
        card.setHolderName(dto.getHolderName());
        card.setCvv(dto.getCvv());
        card.setActive(dto.isActive());

        // Обновляем expiryDate ТОЛЬКО если он не null и не пустой
        if (dto.getExpiryDate() != null) {
            card.setExpiryDate(dto.getExpiryDate());
        }

        return cardRepository.save(card);
    }

    @Override
    public void deleteCard(Long id) {
        Card card = findById(id);
        if (card == null) {
            throw new RuntimeException("Карта с ID " + id + " не найдена");
        }
        cardRepository.deleteById(id);
    }

    @Override
    public List<Card> findAll() {
        return cardRepository.findAll();
    }
}
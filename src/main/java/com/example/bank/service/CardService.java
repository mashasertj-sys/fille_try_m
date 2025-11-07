package com.example.bank.service;

import com.example.bank.model.Account;
import com.example.bank.model.Card;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CardService {

    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;

    @Transactional
    public Card createCardForAccount(Long accountId, Card card) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Счёт не найден"));

        // Проверка: у счёта уже есть карта?
        if (account.getCard() != null) {
            throw new IllegalStateException("К счёту уже привязана карта");
        }

        // Устанавливаем связь
        card.setAccount(account);
        account.setCard(card);  // двусторонняя связь

        return cardRepository.save(card);
    }

    public List<Card> findAll() {
        return cardRepository.findAll();
    }

    public Optional<Card> findById(Long id) {
        return cardRepository.findById(id);
    }

    @Transactional
    public Card update(Long id, Card cardUpdate) {
        Card existing = cardRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Карта не найдена"));

        existing.setCardNumber(cardUpdate.getCardNumber());
        existing.setIssueDate(cardUpdate.getIssueDate());
        existing.setExpiryDate(cardUpdate.getExpiryDate());

        return cardRepository.save(existing);
    }

    @Transactional
    public void deleteById(Long id) {
        cardRepository.deleteById(id);
    }
}
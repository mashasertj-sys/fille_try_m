package com.example.bank.repository;

import com.example.bank.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {

    // Уже есть ли карта с таким номером?
    boolean existsByCardNumber(String cardNumber);

    // Карта по счёту
    Card findByAccountId(Long accountId);
}
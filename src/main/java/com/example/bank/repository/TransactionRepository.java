package com.example.bank.repository;

import com.example.bank.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Все транзакции, где счёт участвует (входящие + исходящие)
    List<Transaction> findByFromAccountIdOrToAccountId(Long fromId, Long toId);

    // Только исходящие
    List<Transaction> findByFromAccountId(Long fromId);

    // Только входящие
    List<Transaction> findByToAccountId(Long toId);
}
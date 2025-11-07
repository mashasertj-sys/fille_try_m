package com.example.bank.repository;

import com.example.bank.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    // Счета клиента
    List<Account> findByClientId(Long clientId);

    // Опционально: проверка уникальности номера счёта
    boolean existsByAccountNumber(String accountNumber);
}
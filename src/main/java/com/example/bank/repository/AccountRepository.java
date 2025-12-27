// src/main/java/com/example/bank/repository/AccountRepository.java
package com.example.bank.repository;

import com.example.bank.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; // ← ДОБАВЬ ЭТУ СТРОКУ
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    // 🔹 ДОБАВЬ ЭТУ СТРОКУ:
    List<Account> findByClientId(Long clientId);
}
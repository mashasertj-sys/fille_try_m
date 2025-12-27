package com.example.bank.repository;

import com.example.bank.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    // Проверка уникальности номера счёта
    boolean existsByAccountNumber(String accountNumber);

    // Поиск всех счетов клиента по client_id
    List<Account> findByClientId(Long clientId);

    // Поиск счёта по номеру счёта (например, для переводов)
    Optional<Account> findByAccountNumber(String accountNumber);

    // Активные счета клиента
    @Query("SELECT a FROM Account a WHERE a.client.id = :clientId AND a.active = true")
    List<Account> findActiveByClientId(@Param("clientId") Long clientId);

    // Суммарный баланс клиента (для отчётов)
    @Query("SELECT SUM(a.balance) FROM Account a WHERE a.client.id = :clientId AND a.active = true")
    Double getTotalBalanceByClientId(@Param("clientId") Long clientId);
}
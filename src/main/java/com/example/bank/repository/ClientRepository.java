package com.example.bank.repository;

import com.example.bank.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    // Проверка: есть ли у клиента счета? (для безопасного удаления)
    @Query("SELECT COUNT(a) > 0 FROM Account a WHERE a.client.id = :clientId")
    boolean hasAccounts(Long clientId);
}
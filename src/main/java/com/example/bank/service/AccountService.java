package com.example.bank.service;

import com.example.bank.model.Account;
import com.example.bank.model.Client;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository accountRepository;
    private final ClientRepository clientRepository;

    // === Создание счёта для клиента ===
    @Transactional
    public Account createAccountForClient(Long clientId, Account account) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Клиент не найден"));

        // Устанавливаем связь
        account.setClient(client);
        client.addAccount(account);  // двусторонняя связь

        return accountRepository.save(account);
    }

    // === Основные CRUD ===
    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    public Optional<Account> findById(Long id) {
        return accountRepository.findById(id);
    }

    @Transactional
    public Account update(Long id, Account accountUpdate) {
        Account existing = accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Счёт не найден"));

        existing.setAccountNumber(accountUpdate.getAccountNumber());
        existing.setType(accountUpdate.getType());
        // balance НЕ обновляем здесь — только через deposit/withdraw!

        return accountRepository.save(existing);
    }

    @Transactional
    public void deleteById(Long id) {
        accountRepository.deleteById(id);
    }

    // === Специфичные операции ===
    public List<Account> findAccountsByClientId(Long clientId) {
        return accountRepository.findByClientId(clientId);
    }

    // Пополнение
    @Transactional
    public Account deposit(Long accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Счёт не найден"));

        account.deposit(amount);  // бизнес-логика из Account.java
        return accountRepository.save(account);
    }

    // Снятие
    @Transactional
    public Account withdraw(Long accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Счёт не найден"));

        account.withdraw(amount);  // ← проверит дебет!
        return accountRepository.save(account);
    }
}
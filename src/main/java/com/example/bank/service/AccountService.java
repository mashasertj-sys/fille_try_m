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

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final ClientRepository clientRepository;

    @Transactional(readOnly = true)
    public Account findById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Счёт с ID " + id + " не найден"));
    }

    @Transactional(readOnly = true)
    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    @Transactional
    public Account create(Account account) {
        // 🔴 Добавлена проверка на null
        if (account.getClient() == null) {
            throw new RuntimeException("Поле 'client' не указано");
        }
        if (account.getClient().getId() == null) {
            throw new RuntimeException("Поле 'client.id' не указано");
        }

        // 🔴 Теперь безопасно:
        Client client = clientRepository.findById(account.getClient().getId())
                .orElseThrow(() -> new RuntimeException("Клиент с ID " + account.getClient().getId() + " не найден"));

        if (accountRepository.existsByAccountNumber(account.getAccountNumber())) {
            throw new RuntimeException("Счёт с номером " + account.getAccountNumber() + " уже существует");
        }

        account.setClient(client);
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }
        if (account.getActive() == null) {
            account.setActive(true);
        }

        return accountRepository.save(account);
    }

    @Transactional
    public Account update(Long id, Account accountDetails) {
        Account existing = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Счёт с ID " + id + " не найден"));

        if (accountDetails.getAccountNumber() != null) {
            existing.setAccountNumber(accountDetails.getAccountNumber());
        }
        if (accountDetails.getCurrency() != null) {
            existing.setCurrency(accountDetails.getCurrency());
        }
        if (accountDetails.getActive() != null) {
            existing.setActive(accountDetails.getActive());
        }

        return accountRepository.save(existing);
    }

    @Transactional
    public void deactivate(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Счёт с ID " + id + " не найден"));
        account.setActive(false);
        accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public List<Account> findByClientId(Long clientId) {
        return accountRepository.findByClientId(clientId);
    }
}
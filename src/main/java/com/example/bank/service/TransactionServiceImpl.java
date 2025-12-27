// src/main/java/com/example/bank/service/TransactionServiceImpl.java
package com.example.bank.service;

import com.example.bank.model.Account;
import com.example.bank.model.Transaction;
import com.example.bank.dto.TransactionCreateRequest;
import com.example.bank.dto.TransferRequest;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionServiceImpl implements TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Override
    @Transactional
    public Transaction createTransaction(Long fromAccountId, Long toAccountId,
                                         BigDecimal amount, String currency,
                                         String description, String status) {
        Transaction tx = new Transaction();
        tx.setFromAccountId(fromAccountId);
        tx.setToAccountId(toAccountId);
        tx.setAmount(amount);
        tx.setCurrency(currency);
        tx.setDescription(description);
        tx.setStatus(status != null ? status : "PENDING");
        return transactionRepository.save(tx);
    }

    @Override
    public Transaction findById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Транзакция с ID " + id + " не найдена"));
    }

    @Override
    @Transactional
    public Transaction updateTransaction(Long id, TransactionCreateRequest dto) {
        Transaction tx = findById(id);

        if (dto.getFromAccountId() != null) tx.setFromAccountId(dto.getFromAccountId());
        if (dto.getToAccountId() != null) tx.setToAccountId(dto.getToAccountId());
        if (dto.getAmount() != null) tx.setAmount(dto.getAmount());
        if (dto.getCurrency() != null) tx.setCurrency(dto.getCurrency());
        if (dto.getDescription() != null) tx.setDescription(dto.getDescription());
        if (dto.getStatus() != null) tx.setStatus(dto.getStatus());

        return transactionRepository.save(tx);
    }

    @Override
    public void deleteTransaction(Long id) {
        if (!transactionRepository.existsById(id)) {
            throw new RuntimeException("Транзакция с ID " + id + " не найдена");
        }
        transactionRepository.deleteById(id);
    }

    // === Бизнес-операция: Перевод между счетами ===
    @Override
    @Transactional
    public Transaction transfer(Long fromAccountId, Long toAccountId,
                                BigDecimal amount, String currency, String description) {
        if (fromAccountId.equals(toAccountId)) {
            throw new IllegalArgumentException("Нельзя перевести деньги самому себе");
        }

        Account fromAccount = accountRepository.findById(fromAccountId)
                .orElseThrow(() -> new RuntimeException("Счёт отправителя не найден"));
        Account toAccount = accountRepository.findById(toAccountId)
                .orElseThrow(() -> new RuntimeException("Счёт получателя не найден"));

        if (!fromAccount.getCurrency().equals(currency) || !toAccount.getCurrency().equals(currency)) {
            throw new IllegalArgumentException("Валюта должна совпадать");
        }

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Недостаточно средств на счёте " + fromAccountId);
        }

        // Обновляем балансы
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        // Создаём транзакцию
        Transaction tx = new Transaction();
        tx.setFromAccountId(fromAccountId);
        tx.setToAccountId(toAccountId);
        tx.setAmount(amount);
        tx.setCurrency(currency);
        tx.setDescription(description != null ? description : "Перевод средств");
        tx.setStatus("COMPLETED");
        return transactionRepository.save(tx);
    }

    @Override
    public List<Transaction> findAll() {
        return transactionRepository.findAll();
    }

    // ❌ УДАЛИ ЭТОТ МЕТОД — ОН ДУБЛИРУЕТСЯ С ТЕМ, ЧТО ЕСТЬ ВЫШЕ!
    // @Override
    // public Transaction findById(Long id) {
    //     return transactionRepository.findById(id)
    //             .orElseThrow(() -> new RuntimeException("Транзакция с ID " + id + " не найдена"));
    // }

}
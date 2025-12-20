package com.example.bank.service;

import com.example.bank.model.Account;
import com.example.bank.model.Transaction;
import com.example.bank.dto.TransactionCreateRequest;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal; // ← ДОБАВИЛИ ИМПОРТ

@Service
public class TransactionServiceImpl implements TransactionService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Transactional
    @Override
    public Transaction createTransaction(Long fromId, Long toId, BigDecimal amount, String currency, String desc) {
        Account from = accountRepository.findById(fromId)
                .orElseThrow(() -> new RuntimeException("Счёт отправителя не найден"));
        Account to = accountRepository.findById(toId)
                .orElseThrow(() -> new RuntimeException("Счёт получателя не найден"));

        if (from.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Недостаточно средств на счёте " + from.getAccountNumber());
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        Transaction tx = new Transaction();
        tx.setFromAccount(from);
        tx.setToAccount(to);
        tx.setAmount(amount);
        tx.setCurrency(currency);
        tx.setDescription(desc);
        tx.setStatus("COMPLETED");

        accountRepository.save(from);
        accountRepository.save(to);
        return transactionRepository.save(tx);
    }

    @Override
    public Transaction findById(Long id) {
        return transactionRepository.findById(id).orElse(null);
    }

    @Override
    public Transaction updateTransaction(Long id, TransactionCreateRequest dto) {
        Transaction tx = findById(id);
        if (tx == null) {
            throw new RuntimeException("Транзакция не найдена");
        }

        tx.setDescription(dto.getDescription());
        tx.setStatus("COMPLETED"); // или другое значение

        return transactionRepository.save(tx);
    }

    @Override
    public void deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
    }
}
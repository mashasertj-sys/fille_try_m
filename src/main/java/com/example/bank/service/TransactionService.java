package com.example.bank.service;

import com.example.bank.model.Account;
import com.example.bank.model.Transaction;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    // === Основной метод: перевод между счетами ===
    @Transactional
    public Transaction transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        // 1. Находим счета
        Account fromAccount = accountRepository.findById(fromAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Счёт-отправитель не найден"));
        Account toAccount = accountRepository.findById(toAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Счёт-получатель не найден"));

        // 2. Защита: нельзя переводить самому себе
        if (fromAccount.equals(toAccount)) {
            throw new IllegalArgumentException("Нельзя перевести деньги на тот же счёт");
        }

        // 3. Выполняем перевод (включает проверку дебета!)
        Transaction.executeTransfer(fromAccount, toAccount, amount);

        // 4. Сохраняем изменения счётов
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        // 5. Создаём и сохраняем транзакцию
        Transaction tx = new Transaction();
        tx.setFromAccount(fromAccount);
        tx.setToAccount(toAccount);
        tx.setAmount(amount);
        tx.setDescription("Перевод средств");

        return transactionRepository.save(tx);
    }

    // === Чтение ===
    public List<Transaction> findAll() {
        return transactionRepository.findAll();
    }

    public Optional<Transaction> findById(Long id) {
        return transactionRepository.findById(id);
    }

    public List<Transaction> findTransactionsByAccountId(Long accountId) {
        return transactionRepository.findByFromAccountIdOrToAccountId(accountId, accountId);
    }

    public List<Transaction> findOutgoingTransactions(Long accountId) {
        return transactionRepository.findByFromAccountId(accountId);
    }

    public List<Transaction> findIncomingTransactions(Long accountId) {
        return transactionRepository.findByToAccountId(accountId);
    }
}
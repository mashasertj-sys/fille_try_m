package com.example.bank.controller;

import java.util.List;
import com.example.bank.model.Card;
import com.example.bank.model.Account;
import com.example.bank.model.Transaction;
import com.example.bank.dto.CardCreateRequest;
import com.example.bank.service.CardService;
import com.example.bank.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

import java.time.LocalDateTime;

// ... другие импорты ...
import com.example.bank.service.TransactionService; // Добавьте этот импорт
import com.example.bank.model.Transaction;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    @Autowired
    private CardService cardService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService; // Добавьте это поле!

    // ... другие методы ...

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<Transaction> withdraw(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        // 1. Проверяем сумму
        if (body.get("amount") == null) {
            throw new RuntimeException("Не указана сумма снятия (amount)");
        }
        BigDecimal amount = new BigDecimal(body.get("amount").toString());

        // 2. Ищем карту и проверяем её существование
        Card card = cardService.findById(id);
        if (card == null) {
            throw new RuntimeException("Карта с ID " + id + " не найдена. Проверьте ID через GET /api/cards");
        }

        // 3. Проверяем, активна ли карта
        if (!card.isActive()) {
            throw new RuntimeException("Операция отклонена: карта заблокирована");
        }

        // 4. Проверяем баланс счета, к которому привязана карта
        Account account = card.getAccount();
        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Недостаточно средств на счете. Текущий баланс: " + account.getBalance());
        }

        // 5. Проводим списание
        account.setBalance(account.getBalance().subtract(amount));
        accountService.updateAccount(account);

        // 6. Регистрируем транзакцию (toAccountId = 0 для снятия наличных)
        Transaction tx = transactionService.createTransaction(
                account.getId(),
                0L, // 0 означает вывод из системы (банкомат)
                amount,
                account.getCurrency(),
                "Снятие наличных. Банкомат: " + body.getOrDefault("atmId", "Неизвестен"),
                "COMPLETED"
        );

        return ResponseEntity.ok(tx);
    }
}
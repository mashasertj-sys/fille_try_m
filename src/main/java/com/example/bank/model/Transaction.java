package com.example.bank.model;

import jakarta.persistence.*;
import lombok.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Транзакция перевода средств между счетами.
 */
@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id", nullable = false)
    @ToString.Exclude
    private Account fromAccount;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id", nullable = false)
    @ToString.Exclude
    private Account toAccount;

    @NotNull
    @DecimalMin(value = "0.01", message = "Сумма перевода должна быть > 0")
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    @Size(max = 255)
    private String description;

    // Запрет перевода на тот же счёт (в конструкторе или сервисе)
    @PrePersist
    private void validateAccounts() {
        if (fromAccount != null && fromAccount.equals(toAccount)) {
            throw new IllegalArgumentException("Нельзя перевести деньги на тот же счёт");
        }
    }

    // === Статический метод для выполнения перевода ===
    /**
     * Выполняет перевод (без сохранения в БД!).
     * Должен вызываться внутри транзакционного сервиса (@Transactional).
     */
    public static void executeTransfer(Account from, Account to, BigDecimal amount) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Счета не могут быть null");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма перевода должна быть положительной");
        }

        // 1. Снимаем со счёта-отправителя
        from.withdraw(amount);

        // 2. Зачисляем на счёт-получатель
        to.deposit(amount);
    }
}
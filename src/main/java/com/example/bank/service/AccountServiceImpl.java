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
public class AccountServiceImpl {  // ← убрали implements AccountService (если интерфейса нет)

    private final AccountRepository accountRepository;
    private final ClientRepository clientRepository;

    // ... все методы (как в предыдущем коде)
}
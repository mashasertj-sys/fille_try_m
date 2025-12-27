package com.example.bank.service;

import com.example.bank.model.Account;
import com.example.bank.dto.AccountCreateRequest;

import java.util.List;

public interface AccountService {
    Account updateAccount(Account account);
    Account createAccount(AccountCreateRequest request);
    Account findById(Long id);
    List<Account> findAll();
    void deleteAccount(Long id);
    List<Account> findByClientId(Long clientId);
}
package com.example.bank.service;

import com.example.bank.model.Client;
import com.example.bank.dto.ClientCreateRequest;
import java.util.List;

public interface ClientService {
    Client createClient(ClientCreateRequest request);
    Client findById(Long id);
    Client updateClient(Long id, ClientCreateRequest request);
    void deleteClient(Long id);
    List<Client> findAll(); // ← ДОБАВИЛИ МЕТОД
}
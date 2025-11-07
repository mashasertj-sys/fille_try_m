package com.example.bank.service;

import com.example.bank.model.Client;
import com.example.bank.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Сервис для управления клиентами.
 * Отвечает за: создание, обновление, удаление, поиск.
 */
@Service  // → Spring создаёт бин этого класса
@RequiredArgsConstructor  // → внедрение зависимостей через конструктор
@Transactional(readOnly = true)  // по умолчанию — только чтение (оптимизация)
public class ClientService {

    private final ClientRepository clientRepository;

    // === CRUD ===

    @Transactional  // ← переопределяет readOnly = true для записи
    public Client save(Client client) {
        // Проверка уникальности email можно добавить в репозиторий или здесь
        return clientRepository.save(client);
    }

    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    public Optional<Client> findById(Long id) {
        return clientRepository.findById(id);
    }

    @Transactional
    public Client update(Long id, Client clientUpdate) {
        Client existing = clientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Клиент не найден"));

        // Обновляем только нужные поля (защита от переопределения ID)
        existing.setFullName(clientUpdate.getFullName());
        existing.setEmail(clientUpdate.getEmail());
        existing.setPhone(clientUpdate.getPhone());

        return clientRepository.save(existing);
    }

    @Transactional
    public void deleteById(Long id) {
        // Проверка: можно ли удалять (например, есть счета?)
        if (clientRepository.hasAccounts(id)) {
            throw new IllegalStateException("Нельзя удалить клиента с активными счетами");
        }
        clientRepository.deleteById(id);
    }
}
package com.example.bank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Главный класс Spring Boot-приложения
@SpringBootApplication
public class BankApplication {

    // Точка входа — сюда попадает управление при запуске
    public static void main(String[] args) {
        // Запускаем Spring Boot
        SpringApplication.run(BankApplication.class, args);
    }
}
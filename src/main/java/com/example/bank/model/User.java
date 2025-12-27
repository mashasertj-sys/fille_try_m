// src/main/java/com/example/bank/model/User.java
package com.example.bank.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_users_username", columnList = "username", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password", nullable = false, length = 100)
    @JsonIgnore // ← КРИТИЧЕСКИ ВАЖНО: не возвращать хэш пароля в API
    private String password;

    @Column(name = "role", nullable = false, length = 20)
    private String role;

    // Вспомогательный метод для Security
    public String getRole() {
        return role;
    }

    // Для Spring Security UserDetails
    public boolean isEnabled() {
        return true;
    }

    public boolean isAccountNonExpired() {
        return true;
    }

    public boolean isAccountNonLocked() {
        return true;
    }

    public boolean isCredentialsNonExpired() {
        return true;
    }
}
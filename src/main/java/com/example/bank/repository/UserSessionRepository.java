// src/main/java/com/example/bank/repository/UserSessionRepository.java
package com.example.bank.repository;

import com.example.bank.model.SessionStatus;
import com.example.bank.model.User;
import com.example.bank.model.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    /**
     * Найти сессию по refresh-токену
     */
    Optional<UserSession> findByRefreshToken(String refreshToken);

    /**
     * Найти активную сессию пользователя по объекту User
     */
    Optional<UserSession> findByUserAndStatus(User user, SessionStatus status);

    /**
     * Найти последнюю активную сессию пользователя (на случай, если вдруг создалось >1)
     */
    @Query("SELECT us FROM UserSession us " +
            "WHERE us.user = :user AND us.status = :status " +
            "ORDER BY us.createdAt DESC")
    Optional<UserSession> findFirstByUserAndStatusOrderByCreatedAtDesc(
            @Param("user") User user,
            @Param("status") SessionStatus status
    );

    /**
     * Удалить все сессии пользователя, кроме указанной (полезно при logout или single-session policy)
     */
    @Query("DELETE FROM UserSession us " +
            "WHERE us.user = :user AND us.id != :exceptSessionId")
    void deleteAllByUserExceptSession(@Param("user") User user, @Param("exceptSessionId") Long exceptSessionId);
}
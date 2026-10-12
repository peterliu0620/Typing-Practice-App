package com.typing.practice.repository;

import com.typing.practice.entity.TypingSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TypingSessionRepository extends JpaRepository<TypingSession, Long> {

    Optional<TypingSession> findByIdAndUserId(Long id, Long userId);
}

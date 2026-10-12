package com.typing.practice.repository;

import com.typing.practice.entity.Mistake;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MistakeRepository extends JpaRepository<Mistake, Long> {

    Page<Mistake> findByUserIdAndTypeAndMasteredFalseOrderByLastErrorAtDesc(Long userId, String type, Pageable pageable);

    Page<Mistake> findByUserIdAndMasteredFalseOrderByLastErrorAtDesc(Long userId, Pageable pageable);

    Optional<Mistake> findByUserIdAndTypeAndRefId(Long userId, String type, Long refId);

    long countByUserIdAndMasteredFalse(Long userId);
}

package com.typing.rank.repository;

import com.typing.rank.entity.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AchievementRepository extends JpaRepository<Achievement, Long> {

    boolean existsByUserIdAndCode(Long userId, String code);

    List<Achievement> findByUserIdOrderByObtainedAtDesc(Long userId);
}

package com.typing.rank.repository;

import com.typing.rank.entity.Checkin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CheckinRepository extends JpaRepository<Checkin, Long> {

    Optional<Checkin> findByUserIdAndCheckinDate(Long userId, LocalDate date);

    List<Checkin> findByUserIdOrderByCheckinDateDesc(Long userId, org.springframework.data.domain.Pageable pageable);

    List<Checkin> findByUserIdAndCheckinDateBetween(Long userId, LocalDate from, LocalDate to);

    long countByUserId(Long userId);
}

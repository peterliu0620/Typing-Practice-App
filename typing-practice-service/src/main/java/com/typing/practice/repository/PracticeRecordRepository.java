package com.typing.practice.repository;

import com.typing.practice.entity.PracticeRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PracticeRecordRepository extends JpaRepository<PracticeRecord, Long> {

    Page<PracticeRecord> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Page<PracticeRecord> findByUserIdAndTypeOrderByCreatedAtDesc(Long userId, String type, Pageable pageable);

    @Query("SELECT r FROM PracticeRecord r WHERE r.userId = :userId AND r.type = :type ORDER BY r.createdAt ASC")
    List<PracticeRecord> findHistoryForChart(@Param("userId") Long userId, @Param("type") String type);

    @Query("SELECT COUNT(r) FROM PracticeRecord r WHERE r.userId = :userId")
    long countByUser(@Param("userId") Long userId);

    @Query("SELECT COALESCE(AVG(r.wpm), 0) FROM PracticeRecord r WHERE r.userId = :userId")
    double avgWpmByUser(@Param("userId") Long userId);

    @Query("SELECT COALESCE(MAX(r.wpm), 0) FROM PracticeRecord r WHERE r.userId = :userId")
    int maxWpmByUser(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(r.durationSec), 0) FROM PracticeRecord r WHERE r.userId = :userId")
    long totalDurationByUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(r) FROM PracticeRecord r WHERE r.userId = :userId AND r.createdAt >= :since")
    long countByUserSince(@Param("userId") Long userId, @Param("since") java.time.LocalDateTime since);

    @Query("SELECT COALESCE(AVG(r.accuracy), 0) FROM PracticeRecord r WHERE r.userId = :userId")
    double avgAccuracyByUser(@Param("userId") Long userId);
}

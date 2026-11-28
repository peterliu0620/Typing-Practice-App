package com.typing.rank.repository;

import com.typing.rank.entity.RankEntry;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RankEntryRepository extends JpaRepository<RankEntry, Long> {

    /**
     * 排行榜：周期内每个用户取最高速度，按速度降序。
     * 中文类（chinese / chinese_char）按 CPM 排名，代码/词汇按 WPM。
     * period: day / week / all
     */
    @Query("SELECT r FROM RankEntry r WHERE r.createdAt >= :since " +
            "AND (:type IS NULL OR r.type = :type) " +
            "AND (:subject IS NULL OR r.subject = :subject) " +
            "AND (CASE WHEN r.type IN ('chinese', 'chinese_char') THEN r.cpm ELSE r.wpm END) = " +
            "(SELECT MAX(CASE WHEN r2.type IN ('chinese', 'chinese_char') THEN r2.cpm ELSE r2.wpm END) " +
            "FROM RankEntry r2 WHERE r2.userId = r.userId " +
            "AND r2.createdAt >= :since AND (:type IS NULL OR r2.type = :type) " +
            "AND (:subject IS NULL OR r2.subject = :subject)) " +
            "GROUP BY r.userId " +
            "ORDER BY MAX(CASE WHEN r.type IN ('chinese', 'chinese_char') THEN r.cpm ELSE r.wpm END) DESC")
    List<RankEntry> findLeaderboard(@Param("since") java.time.LocalDateTime since,
                                    @Param("type") String type,
                                    @Param("subject") String subject,
                                    Pageable pageable);

    @Query("SELECT COUNT(DISTINCT r.userId) FROM RankEntry r WHERE r.type = :type")
    long countDistinctUsersByType(@Param("type") String type);

    boolean existsByUserIdAndType(Long userId, String type);
}

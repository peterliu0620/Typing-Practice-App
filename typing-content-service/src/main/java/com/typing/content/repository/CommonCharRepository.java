package com.typing.content.repository;

import com.typing.content.entity.CommonChar;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommonCharRepository extends JpaRepository<CommonChar, Long> {

    @Query("SELECT c FROM CommonChar c WHERE (:unit = 0 OR c.unit = :unit) " +
            "AND (:difficulty = 0 OR c.difficulty = :difficulty) " +
            "AND (:keyword IS NULL OR LOWER(c.ch) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.pinyin) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.word) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "ORDER BY c.sortNo")
    Page<CommonChar> search(@Param("unit") int unit,
                            @Param("difficulty") int difficulty,
                            @Param("keyword") String keyword,
                            Pageable pageable);

    @Query("SELECT c FROM CommonChar c WHERE (:unit = 0 OR c.unit = :unit) " +
            "AND (:difficulty = 0 OR c.difficulty = :difficulty) ORDER BY FUNCTION('RAND')")
    List<CommonChar> random(@Param("unit") int unit,
                            @Param("difficulty") int difficulty,
                            Pageable pageable);

    @Query("SELECT DISTINCT c.unit FROM CommonChar c ORDER BY c.unit")
    List<Integer> findUnits();

    @Query("SELECT DISTINCT c.difficulty FROM CommonChar c ORDER BY c.difficulty")
    List<Integer> findDifficulties();

    long countByUnit(int unit);
}

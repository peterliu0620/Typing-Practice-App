package com.typing.content.repository;

import com.typing.content.entity.ChineseText;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChineseTextRepository extends JpaRepository<ChineseText, Long> {

    @Query("SELECT c FROM ChineseText c WHERE c.category = :category " +
            "AND (:difficulty = 0 OR c.difficulty = :difficulty) " +
            "AND (:keyword IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.author) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.content) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<ChineseText> search(@Param("category") String category,
                             @Param("difficulty") int difficulty,
                             @Param("keyword") String keyword,
                             Pageable pageable);

    @Query("SELECT c FROM ChineseText c WHERE c.category = :category ORDER BY FUNCTION('RAND')")
    List<ChineseText> randomByCategory(@Param("category") String category, Pageable pageable);

    @Query("SELECT DISTINCT c.difficulty FROM ChineseText c WHERE c.category = :category ORDER BY c.difficulty")
    List<Integer> findDifficultiesByCategory(@Param("category") String category);

    long countByCategory(String category);
}

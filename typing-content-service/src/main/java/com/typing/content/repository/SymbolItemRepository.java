package com.typing.content.repository;

import com.typing.content.entity.SymbolItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SymbolItemRepository extends JpaRepository<SymbolItem, Long> {

    @Query("SELECT s FROM SymbolItem s WHERE s.lang = :lang " +
            "AND (:category IS NULL OR s.category = :category) " +
            "AND (:difficulty = 0 OR s.difficulty = :difficulty) " +
            "ORDER BY s.difficulty, s.id")
    Page<SymbolItem> search(@Param("lang") String lang,
                            @Param("category") String category,
                            @Param("difficulty") int difficulty,
                            Pageable pageable);

    @Query("SELECT s FROM SymbolItem s WHERE s.lang = :lang " +
            "AND (:category IS NULL OR s.category = :category) " +
            "AND (:difficulty = 0 OR s.difficulty = :difficulty) " +
            "ORDER BY FUNCTION('RAND')")
    List<SymbolItem> random(@Param("lang") String lang,
                            @Param("category") String category,
                            @Param("difficulty") int difficulty,
                            Pageable pageable);

    @Query("SELECT DISTINCT s.category FROM SymbolItem s WHERE s.lang = :lang")
    List<String> findCategoriesByLang(@Param("lang") String lang);

    long countByLang(String lang);
}

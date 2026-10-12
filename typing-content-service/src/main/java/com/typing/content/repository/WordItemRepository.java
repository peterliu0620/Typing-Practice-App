package com.typing.content.repository;

import com.typing.content.entity.WordItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WordItemRepository extends JpaRepository<WordItem, Long> {

    @Query("SELECT w FROM WordItem w WHERE w.book = :book " +
            "AND (:unit = 0 OR w.unit = :unit) " +
            "AND (:keyword IS NULL OR LOWER(w.word) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(w.translation) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<WordItem> search(@Param("book") String book,
                          @Param("unit") int unit,
                          @Param("keyword") String keyword,
                          Pageable pageable);

    @Query("SELECT w FROM WordItem w WHERE w.book = :book ORDER BY FUNCTION('RAND')")
    List<WordItem> randomByBook(@Param("book") String book, Pageable pageable);

    @Query("SELECT DISTINCT w.unit FROM WordItem w WHERE w.book = :book ORDER BY w.unit")
    List<Integer> findUnitsByBook(@Param("book") String book);

    long countByBook(String book);
}

package com.typing.content.repository;

import com.typing.content.entity.CodeSnippet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CodeSnippetRepository extends JpaRepository<CodeSnippet, Long> {

    Page<CodeSnippet> findByLang(String lang, Pageable pageable);

    Page<CodeSnippet> findByLangAndCategory(String lang, String category, Pageable pageable);

    Page<CodeSnippet> findByLangAndDifficulty(String lang, int difficulty, Pageable pageable);

    @Query("SELECT s FROM CodeSnippet s WHERE s.lang = :lang " +
            "AND (:category IS NULL OR s.category = :category) " +
            "AND (:difficulty = 0 OR s.difficulty = :difficulty) " +
            "AND (:keyword IS NULL OR LOWER(s.title) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<CodeSnippet> search(@Param("lang") String lang,
                             @Param("category") String category,
                             @Param("difficulty") int difficulty,
                             @Param("keyword") String keyword,
                             Pageable pageable);

    @Query("SELECT s FROM CodeSnippet s WHERE s.lang = :lang ORDER BY FUNCTION('RAND')")
    List<CodeSnippet> randomByLang(@Param("lang") String lang, Pageable pageable);

    @Query("SELECT DISTINCT s.category FROM CodeSnippet s WHERE s.lang = :lang")
    List<String> findCategoriesByLang(@Param("lang") String lang);

    @Query("SELECT DISTINCT s.difficulty FROM CodeSnippet s WHERE s.lang = :lang ORDER BY s.difficulty")
    List<Integer> findDifficultiesByLang(@Param("lang") String lang);

    long countByLang(String lang);
}

package com.longtn.vocab.repository;

import com.longtn.vocab.model.Vocabulary;
import com.longtn.vocab.model.WordDefinition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VocabularyRepository extends JpaRepository<Vocabulary,Long> {
    Optional<Vocabulary> findByWordLowercase(String wordLowercase);

    @Query("SELECT v FROM Vocabulary v WHERE v.wordLowercase LIKE CONCAT('%' ,:query, '%') ORDER BY v.frequencyRank ASC, v.totalOccurrences DESC")
    Page<Vocabulary> findByWordLowercaseStartingWith(@Param("query") String query, Pageable pageable);

    @Query(value = "SELECT * FROM vocabulary WHERE MATCH(word, word_type) AGAINST (:query IN BOOLEAN MODE) LIMIT :limit", nativeQuery = true)
    List<Vocabulary> searchByFullText(@Param("query") String query, @Param("limit") int limit);

    @Query("SELECT v FROM Vocabulary v WHERE v.word IN :words")
    List<Vocabulary> findByWordIn(@Param("words") List<String> words);

}

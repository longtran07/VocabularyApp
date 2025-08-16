package com.longtn.vocab.repository;

import com.longtn.vocab.model.Vocabulary;
import com.longtn.vocab.model.WordDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WordDefinitionRepository extends JpaRepository<WordDefinition, Long> {
    Optional<WordDefinition> findByVocabularyAndIsPrimary(Vocabulary vocabulary, boolean isPrimary);
    List<WordDefinition> findByVocabulary(Vocabulary vocabulary);
    List<WordDefinition> findByVocabularyAndIsPrimaryTrue(Vocabulary vocabulary);

    // Thêm các method hữu ích khác:
    @Query("SELECT wd FROM WordDefinition wd WHERE wd.vocabulary.id = :vocabularyId ORDER BY wd.createdAt DESC")
    List<WordDefinition> findByVocabularyIdOrderByCreatedAtDesc(@Param("vocabularyId") Long vocabularyId);

    @Query("""
        SELECT wd FROM WordDefinition wd 
        WHERE wd.vocabulary.id IN :vocabularyIds 
        AND wd.isPrimary = true
    """)
    List<WordDefinition> findPrimaryDefinitionsByVocabularyIds(@Param("vocabularyIds") List<Long> vocabularyIds);

    @Query("""
        SELECT COUNT(wd) FROM WordDefinition wd 
        WHERE wd.vocabulary.id = :vocabularyId
    """)
    long countByVocabularyId(@Param("vocabularyId") Long vocabularyId);

    // Search trong definitions
    @Query("""
        SELECT wd FROM WordDefinition wd 
        WHERE wd.vocabulary.id = :vocabularyId 
        AND (wd.definitionVietnamese LIKE %:keyword% 
             OR wd.definitionEnglish LIKE %:keyword%
             OR wd.exampleSentence LIKE %:keyword%)
    """)
    List<WordDefinition> searchInDefinitions(
            @Param("vocabularyId") Long vocabularyId,
            @Param("keyword") String keyword);

    List<WordDefinition> findByVocabularyId(Long id);
}

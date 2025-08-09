package com.longtn.vocab.repository;

import com.longtn.vocab.model.WordDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WordDefinitionRepository extends JpaRepository<WordDefinition,Long> {

    Optional<WordDefinition> findByVocabularyIdAndIsPrimary(Long vocabularyId, boolean isPrimary);
    List<WordDefinition> findByVocabularyId(Long vocabularyId);

    List<WordDefinition> findByVocabularyIdAndIsPrimaryTrue(Long vocabularyId);

    @Query("SELECT wd FROM WordDefinition wd WHERE wd.vocabularyId = :vocabId ORDER BY wd.isPrimary DESC, wd.usageFrequency DESC")
    List<WordDefinition> findByVocabularyIdOrderedByPriority(@Param("vocabId") Long vocabularyId);
}

package com.longtn.vocab.repository;

import com.longtn.vocab.model.ReadingSession;
import com.longtn.vocab.model.TextAnnotation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TextAnnotationRepository extends JpaRepository<TextAnnotation,Long> {
    @Query("""
        SELECT ta FROM TextAnnotation ta 
        JOIN FETCH ta.vocabulary v 
        LEFT JOIN FETCH ta.wordDefinition wd
        WHERE ta.readingSessionId = :sessionId 
        ORDER BY ta.startPosition ASC
    """)
    List<TextAnnotation> findBySessionIdWithVocabularyOrderByPosition(@Param("sessionId") Long sessionId);

    @Query("""
    SELECT COUNT(ta) > 0 FROM TextAnnotation ta 
    WHERE ta.readingSessionId = :sessionId 
      AND ta.vocabularyId = :vocabularyId
""")
    Boolean existsBySessionIdAndVocabularyId(
            @Param("sessionId") Long sessionId,
            @Param("vocabularyId") Long vocabularyId
    );

    @Query("""
    SELECT ta FROM TextAnnotation ta 
    WHERE ta.readingSessionId = :sessionId 
      AND ta.startPosition = :startPosition 
      AND ta.endPosition = :endPosition
    """)
    Optional<TextAnnotation> findBySessionIdAndPositionRange(
            @Param("sessionId") Long sessionId,
            @Param("startPosition") int startPosition,
            @Param("endPosition") int endPosition
    );

    int countByReadingSessionId(Long sessionId);
}

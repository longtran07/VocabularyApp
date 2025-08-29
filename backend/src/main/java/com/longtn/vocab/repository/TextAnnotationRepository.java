package com.longtn.vocab.repository;

import com.longtn.vocab.model.TextAnnotation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TextAnnotationRepository extends JpaRepository<TextAnnotation, Long> {

    @Query("""
        SELECT ta FROM TextAnnotation ta 
        JOIN FETCH ta.vocabulary v 
        LEFT JOIN FETCH ta.wordDefinition wd
        WHERE ta.readingSession.id = :sessionId 
        ORDER BY ta.startPosition ASC
    """)
    List<TextAnnotation> findBySessionIdWithVocabularyOrderByPosition(@Param("sessionId") Long sessionId);

    @Query("""
        SELECT COUNT(ta) > 0 FROM TextAnnotation ta 
        WHERE ta.readingSession.id = :sessionId 
          AND ta.vocabulary.id = :vocabularyId
    """)
    Boolean existsBySessionIdAndVocabularyId(
            @Param("sessionId") Long sessionId,
            @Param("vocabularyId") Long vocabularyId
    );

    @Query("""
        SELECT ta FROM TextAnnotation ta 
        WHERE ta.readingSession.id = :sessionId 
          AND ta.startPosition = :startPosition 
          AND ta.endPosition = :endPosition
    """)
    Optional<TextAnnotation> findBySessionIdAndPositionRange(
            @Param("sessionId") Long sessionId,
            @Param("startPosition") int startPosition,
            @Param("endPosition") int endPosition
    );

    // Cách 1: Sử dụng query method naming convention (RECOMMENDED)
    int countByReadingSessionId(Long sessionId);

    // Cách 2: Hoặc sử dụng custom query
    @Query("SELECT COUNT(ta) FROM TextAnnotation ta WHERE ta.readingSession.id = :sessionId")
    int countByReadingSessionIdCustom(@Param("sessionId") Long sessionId);

    // Thêm các method hữu ích khác:
    List<TextAnnotation> findByReadingSessionIdOrderByStartPositionAsc(Long sessionId);

    List<TextAnnotation> findByVocabularyId(Long vocabularyId);

    @Query("""
        SELECT ta FROM TextAnnotation ta 
        JOIN FETCH ta.vocabulary v 
        WHERE ta.readingSession.id = :sessionId 
          AND ta.firstEncounter = true
    """)
    List<TextAnnotation> findFirstEncountersBySessionId(@Param("sessionId") Long sessionId);
}

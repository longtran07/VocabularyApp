package com.longtn.vocab.repository;

import com.longtn.vocab.dtos.response.FullSessionResponseDTO;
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
    int countByReadingSessionId(@Param("sessionId")  Long sessionId);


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

    @Query("""
         SELECT new com.longtn.vocab.dtos.response.SessionWordsResponseDTO.SessionWordDTO(
            v.id, 
            v.word, 
            wd.definitionVietnamese,
            v.pronunciationIpa,
            ta.personalDifficulty,
            ta.annotationTimestamp,
            ta.id
        )
        FROM TextAnnotation ta
        JOIN ta.vocabulary v
        JOIN WordDefinition wd ON wd.vocabulary.id = v.id AND wd.isPrimary = true
        WHERE ta.readingSession.id = :sessionId
        ORDER BY ta.annotationTimestamp DESC
        """)
    List<com.longtn.vocab.dtos.response.SessionWordsResponseDTO.SessionWordDTO> findWordsBySessionId(@Param("sessionId") Long sessionId);

    @Query("SELECT COUNT(ta) FROM TextAnnotation ta WHERE ta.readingSession.id = :sessionId")
    Integer countWordsBySessionId(@Param("sessionId") Long sessionId);

    @Query("""
        SELECT new com.longtn.vocab.dtos.response.FullSessionResponseDTO.AnnotationDTO(
            ta.startPosition,
            ta.endPosition,
            ta.selectedText,
            ta.vocabulary.word,
            ta.vocabulary.pronunciationIpa,
            wd.definitionVietnamese,
            ta.highlightColor,
            ta.personalDifficulty,
            ta.id
        )
        FROM TextAnnotation ta
        JOIN ta.vocabulary v
        JOIN WordDefinition wd ON wd.vocabulary = v AND wd.isPrimary = true
        WHERE ta.readingSession.id = :sessionId
        ORDER BY ta.startPosition
        """)
    List<FullSessionResponseDTO.AnnotationDTO> findAnnotationsBySessionId(@Param("sessionId") Long sessionId);

    @Query("SELECT AVG(ta.personalDifficulty) FROM TextAnnotation ta WHERE ta.readingSession.id = :sessionId")
    Double getAverageDifficultyBySessionId(@Param("sessionId") Long sessionId);


}

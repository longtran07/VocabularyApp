package com.longtn.vocab.service;

import com.longtn.vocab.dtos.request.CreateAnnotationRequest;
import com.longtn.vocab.dtos.response.AnnotationBySessionIdResponse;
import com.longtn.vocab.dtos.response.AnnotationInfo;
import com.longtn.vocab.dtos.response.CreateAnnotationResponse;
import com.longtn.vocab.dtos.response.VocabularyInfo;
import com.longtn.vocab.exception.AnnotationNotFoundException;
import com.longtn.vocab.exception.SessionNotFoundException;
import com.longtn.vocab.exception.ValidationException;
import com.longtn.vocab.model.ReadingSession;
import com.longtn.vocab.model.TextAnnotation;
import com.longtn.vocab.model.Vocabulary;
import com.longtn.vocab.model.WordDefinition;
import com.longtn.vocab.repository.ReadingSessionRepository;
import com.longtn.vocab.repository.TextAnnotationRepository;
import com.longtn.vocab.repository.VocabularyRepository;
import com.longtn.vocab.repository.WordDefinitionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TextAnnotationServiceImpl implements  TextAnnotationService {
ReadingSessionRepository sessionRepository;
VocabularyRepository vocabularyRepository;
TextAnnotationRepository annotationRepository;
WordDefinitionRepository wordDefinitionRepository;
@Override
@Transactional
public CreateAnnotationResponse createAnnotation(CreateAnnotationRequest request){

        ReadingSession session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new SessionNotFoundException("Session not found: " + request.getSessionId()));

        // Thêm validation cho position
        if (request.getStartPosition() < 0 ||
                request.getEndPosition() > request.getFullText().length() ||
                request.getStartPosition() >= request.getEndPosition()) {
            throw new ValidationException("Invalid text position");
        }

        String actualText = request.getFullText().substring(
                request.getStartPosition(), request.getEndPosition()
        );
        if (!actualText.equals(request.getSelectedText())) {
            throw new RuntimeException("Selected text doesn't match position");
        }

        Optional<TextAnnotation> exitingAnnotation = annotationRepository.findBySessionIdAndPositionRange(
                request.getSessionId(), request.getStartPosition(), request.getEndPosition()
        );

        if(exitingAnnotation.isPresent()) {
            throw new RuntimeException("Annotation already exists at this position");
        }

        Optional<Vocabulary> exitingVocabulary = vocabularyRepository.findByWordLowercase(request.getSelectedText().toLowerCase());
        Vocabulary vocabulary;
        boolean isNewVocabulary = false;
        if(exitingVocabulary.isPresent()) {
            vocabulary = exitingVocabulary.get();
            isNewVocabulary = false;
            if(request.getIpa()  != null && vocabulary.getPronunciationIpa() == null) {
                vocabulary.setPronunciationIpa(request.getIpa());
                vocabularyRepository.save(vocabulary);
            }
        }else {
            vocabulary = new Vocabulary();
            vocabulary.setWord(request.getSelectedText());
            vocabulary.setWordLowercase(request.getSelectedText().toLowerCase());
            vocabulary.setPronunciationIpa(request.getIpa());
            vocabulary.setDifficultyLevel(1); // Default
            vocabulary = vocabularyRepository.save(vocabulary);

            WordDefinition definition = new WordDefinition();
            definition.setVocabularyId(vocabulary.getId());
            definition.setDefinitionVietnamese(request.getVietnameseMeaning());
            definition.setIsPrimary(true);
            wordDefinitionRepository.save(definition);

            isNewVocabulary = true;
        }

        boolean isNewForSession = !annotationRepository.existsBySessionIdAndVocabularyId(
                request.getSessionId(), vocabulary.getId()
        );

        if(isNewForSession) {
            session.setNewWordsCount(session.getNewWordsCount() + 1);
            sessionRepository.save(session);
        }

        TextAnnotation annotation = new TextAnnotation();
        annotation.setReadingSession(session);
        annotation.setReadingSessionId(request.getSessionId());
        annotation.setVocabulary(vocabulary);
        annotation.setVocabularyId(vocabulary.getId());
        annotation.setStartPosition(request.getStartPosition());
        annotation.setEndPosition(request.getEndPosition());
        annotation.setSelectedText(request.getSelectedText());
        annotation.setContextBefore(
                extractContextBefore(request.getFullText(), request.getStartPosition(), 75)
        );
        annotation.setContextAfter(
                extractContextAfter(request.getFullText(), request.getEndPosition(), 75)
        );
        annotation.setAnnotationNote(request.getNote());
        annotationRepository.save(annotation);

        VocabularyInfo vocabularyInfo = new VocabularyInfo();
        vocabularyInfo.setVocabularyId(vocabulary.getId());
        vocabularyInfo.setWord(vocabulary.getWord());
        vocabularyInfo.setPronunciationIPA(vocabulary.getPronunciationIpa());
        WordDefinition primaryDef = wordDefinitionRepository
                .findByVocabularyIdAndIsPrimary(vocabulary.getId(), true)
                .orElse(null);

        if (primaryDef != null) {
            vocabularyInfo.setVietnameseMeaning(primaryDef.getDefinitionVietnamese());
        }

        CreateAnnotationResponse response = new CreateAnnotationResponse();
        response.setAnnotationId(annotation.getId());
        response.setVocabularyId(vocabulary.getId());
        response.setSelectedText(annotation.getSelectedText());
        response.setStartPosition(annotation.getStartPosition());
        response.setEndPosition(annotation.getEndPosition());
        response.setHighlightColor(annotation.getHighlightColor());
        response.setCreatedAt(annotation.getAnnotationTimestamp());
        response.setIsNewVocabulary(isNewVocabulary);
        response.setSessionNewWordsCount(session.getNewWordsCount());
        response.setVocabulary(vocabularyInfo);

        return response;
    }

    @Override
    @Transactional
    public boolean deleteAnnotation(Long annotationId) {
        try {
            TextAnnotation annotation = annotationRepository.findById(annotationId)
                    .orElseThrow(() -> new AnnotationNotFoundException("Annotation not found: " + annotationId));

            // 2. Get session info trước khi delete
            Long sessionId = annotation.getReadingSessionId();
            ReadingSession session = sessionRepository.findById(sessionId)
                    .orElseThrow(() -> new SessionNotFoundException("Session not found"));

            annotationRepository.delete(annotation);

            int newCount = Math.max(0, session.getNewWordsCount() - 1);
            session.setNewWordsCount(newCount);
            sessionRepository.save(session);
            return true;
        }catch (Exception e) {
            return false;
        }



    }

    @Override
    public List<AnnotationInfo> getSessionAnnotations(Long sessionId) {
        ReadingSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException("Session not found: " + sessionId));

        // Optional: Check ownership
//         if (!session.getUserId().equals(getCurrentUserId())) {
//             throw new AccessDeniedException("Access denied");
//         }

        List<TextAnnotation> annotations = annotationRepository
                .findBySessionIdWithVocabularyOrderByPosition(sessionId);


        return annotations.stream()
                .map(this::mapToAnnotationResponse)
                .collect(Collectors.toList());
    }

    private AnnotationInfo mapToAnnotationResponse(TextAnnotation annotation) {
        AnnotationInfo response = new AnnotationInfo();
        response.setAnnotationId(annotation.getId());
        response.setSelectedText(annotation.getSelectedText());
        response.setStartPosition(annotation.getStartPosition());
        response.setEndPosition(annotation.getEndPosition());
        response.setContextBefore(annotation.getContextBefore());
        response.setContextAfter(annotation.getContextAfter());
        response.setHighlightColor(annotation.getHighlightColor());
        response.setPersonalDifficulty(annotation.getPersonalDifficulty());
        response.setAnnotationNote(annotation.getAnnotationNote());

        // Map vocabulary
        if (annotation.getVocabulary() != null) {
            response.setVocabulary(mapToVocabularyInfo(annotation.getVocabulary()));
        }

        return response;
    }

    private VocabularyInfo mapToVocabularyInfo(Vocabulary vocabulary) {
        VocabularyInfo info = new VocabularyInfo();
        info.setVocabularyId(vocabulary.getId());
        info.setWord(vocabulary.getWord());
        info.setPronunciationIPA(vocabulary.getPronunciationIpa());
        info.setWordType(vocabulary.getWordType());
        info.setDifficultyLevel(vocabulary.getDifficultyLevel());
        WordDefinition primaryDef = wordDefinitionRepository
                .findByVocabularyIdAndIsPrimary(vocabulary.getId(), true)
                .orElse(null);

        if (primaryDef != null) {
            info.setVietnameseMeaning(primaryDef.getDefinitionVietnamese());
        }

        return info;
    }

    private String extractContextBefore(String fullText, int position, int maxLength) {
        if (fullText == null || position <= 0) {
            return "";
        }

        // Đảm bảo không vượt quá boundaries
        int start = Math.max(0, position - maxLength);  // Không âm
        int end = Math.min(position, fullText.length()); // Không vượt text length

        if (start >= end) {
            return "";
        }

        return fullText.substring(start, end).trim();
    }

    private String extractContextAfter(String fullText, int position, int maxLength) {
        if (fullText == null || position >= fullText.length()) {
            return "";
        }

        // Đảm bảo không vượt quá boundaries
        int start = Math.max(0, Math.min(position, fullText.length()));
        int end = Math.min(fullText.length(), position + maxLength);

        if (start >= end) {
            return "";
        }

        return fullText.substring(start, end).trim();
    }
}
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
WHERE ta.readingSession.id = :sessionId
ORDER BY ta.startPosition
""")
List<TextAnnotation> findBySessionIdWithVocabularyAndDefinitions(@Param("sessionId") Long sessionId);

    @Query("""
        SELECT ta FROM TextAnnotation ta 
        JOIN FETCH ta.vocabulary v 
        LEFT JOIN FETCH ta.wordDefinition wd
        WHERE ta.readingSessionId = :sessionId 
        ORDER BY ta.startPosition ASC
    """)
    List<TextAnnotation> findBySessionIdWithVocabularyOrderByPosition(@Param("sessionId") Long sessionId);

    Boolean existsBySessionIdAndVocabularyId(Long sessionId, Long vocabularyId);

    Optional<TextAnnotation> findBySessionIdAndPositionRange(Long sessionId, int startPosition, int endPosition);

    int countByReadingSessionId(Long sessionId);
}

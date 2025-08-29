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
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)

public class TextAnnotationServiceImpl implements  TextAnnotationService {
    ReadingSessionRepository sessionRepository;
    VocabularyRepository vocabularyRepository;
    TextAnnotationRepository annotationRepository;
    WordDefinitionRepository wordDefinitionRepository;
    @Override
    @Transactional
    public CreateAnnotationResponse createAnnotation(CreateAnnotationRequest request){
        WordDefinition wordDefinition;

        ReadingSession session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new SessionNotFoundException("Session not found: " + request.getSessionId()));

        // Thêm validation cho positi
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
            wordDefinition = findOrCreateDefinition(vocabulary, request.getVietnameseMeaning());
        }else {
            vocabulary = new Vocabulary();
            vocabulary.setWord(request.getSelectedText());
            vocabulary.setWordLowercase(request.getSelectedText().toLowerCase());
            vocabulary.setPronunciationIpa(request.getIpa());
            vocabulary.setDifficultyLevel(1); // Default
            vocabulary = vocabularyRepository.save(vocabulary);

            wordDefinition = new WordDefinition();
            wordDefinition.setVocabulary(vocabulary);
            wordDefinition.setDefinitionVietnamese(request.getVietnameseMeaning());
            wordDefinition.setIsPrimary(true);
            wordDefinition = wordDefinitionRepository.save(wordDefinition);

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
        annotation.setVocabulary(vocabulary);
        annotation.setWordDefinition(wordDefinition);
        annotation.setStartPosition(request.getStartPosition());
        annotation.setEndPosition(request.getEndPosition());
        annotation.setSelectedText(request.getSelectedText());
        annotation.setAnnotationNote(request.getNote());

        annotation.setContextBefore(extractContextBefore(session.getOriginalText(),
                request.getStartPosition(), 75));
        annotation.setContextAfter(extractContextAfter(session.getOriginalText(),
                request.getEndPosition(), 75));

        annotationRepository.save(annotation);

        VocabularyInfo vocabularyInfo = new VocabularyInfo();
        vocabularyInfo.setVocabularyId(vocabulary.getId());
        vocabularyInfo.setWord(vocabulary.getWord());
        vocabularyInfo.setPronunciationIPA(vocabulary.getPronunciationIpa());
        vocabularyInfo.setVietnameseMeaning(wordDefinition.getDefinitionVietnamese());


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
    public void deleteAnnotation(Long annotationId) {
        TextAnnotation annotation = annotationRepository.findById(annotationId)
                .orElseThrow(() -> new AnnotationNotFoundException("Annotation not found: " + annotationId));

        ReadingSession session = annotation.getReadingSession();
        Long vocabularyId = annotation.getVocabulary().getId();
        Long sessionId = session.getId();

        // Delete annotation first
        annotationRepository.delete(annotation);
        boolean hasOtherAnnotations = annotationRepository
                .existsBySessionIdAndVocabularyId(sessionId, vocabularyId);

        if (!hasOtherAnnotations) {
            session.setNewWordsCount(Math.max(0, session.getNewWordsCount() - 1));
            sessionRepository.save(session);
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
        response.setAnnotationNote(annotation.getAnnotationNote());

        // Map vocabulary
        if (annotation.getVocabulary() != null) {
            VocabularyInfo vocabInfo = new VocabularyInfo();
            vocabInfo.setVocabularyId(annotation.getVocabulary().getId());
            vocabInfo.setWord(annotation.getVocabulary().getWord());
            vocabInfo.setPronunciationIPA(annotation.getVocabulary().getPronunciationIpa());
            vocabInfo.setWordType(annotation.getVocabulary().getWordType());
            vocabInfo.setDifficultyLevel(annotation.getVocabulary().getDifficultyLevel());

            // Dùng wordDefinition từ annotation thay vì query lại
            if (annotation.getWordDefinition() != null) {
                vocabInfo.setVietnameseMeaning(annotation.getWordDefinition().getDefinitionVietnamese());
            }

            response.setVocabulary(vocabInfo);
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
                .findByVocabularyAndIsPrimary(vocabulary, true)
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

    private WordDefinition findOrCreateDefinition(Vocabulary vocabulary, String vietnameseMeaning) {
        // Check if this exact meaning exists
        List<WordDefinition> definitions = wordDefinitionRepository
                .findByVocabularyIdOrderByIsPrimaryDesc(vocabulary.getId());

        Optional<WordDefinition> existingDef = definitions.stream()
                .filter(def -> vietnameseMeaning.trim().equalsIgnoreCase(def.getDefinitionVietnamese().trim()))
                .findFirst();

        if (existingDef.isPresent()) {
            return existingDef.get();
        }

        // Create new definition
        WordDefinition newDef = new WordDefinition();
        newDef.setVocabulary(vocabulary);
        newDef.setDefinitionVietnamese(vietnameseMeaning);
        newDef.setIsPrimary(definitions.isEmpty()); // Primary nếu là definition đầu tiên

        return wordDefinitionRepository.save(newDef);
    }

}

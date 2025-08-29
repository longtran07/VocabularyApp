package com.longtn.vocab.mapper;

import com.longtn.vocab.dtos.response.AnnotationInfo;
import com.longtn.vocab.dtos.response.SessionDetailResponse;
import com.longtn.vocab.dtos.response.SessionInfo;
import com.longtn.vocab.dtos.response.VocabularyInfo;
import com.longtn.vocab.model.ReadingSession;
import com.longtn.vocab.model.TextAnnotation;
import com.longtn.vocab.model.Vocabulary;
import com.longtn.vocab.model.WordDefinition;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class SessionMapper {

    public SessionDetailResponse mapToDetailResponse(ReadingSession session, List<TextAnnotation> annotations) {
        SessionDetailResponse response = new SessionDetailResponse();
        response.setSession(mapToSessionInfo(session));
        response.setAnnotations(mapToAnnotationInfoList(annotations));
        return response;
    }

    public SessionInfo mapToSessionInfo(ReadingSession session) {
        SessionInfo info = new SessionInfo();
        info.setId(session.getId());
        info.setTitle(session.getTitle());                    // ← ADD
        info.setStatus(session.getStatus());                  // ← ADD
        info.setIsEditable(session.isEditable());             // ← ADD
        info.setTotalWordCount(session.getTotalWordCount());
        info.setNewWordsCount(session.getNewWordsCount());
        info.setSessionDate(session.getSessionDate());
        info.setCreatedAt(session.getCreatedAt());
        info.setNotes(session.getNotes());
        return info;
    }

    private List<AnnotationInfo> mapToAnnotationInfoList(List<TextAnnotation> annotations) {
        return annotations.stream()
                .map(this::mapToAnnotationInfo)
                .collect(Collectors.toList());
    }

    private AnnotationInfo mapToAnnotationInfo(TextAnnotation annotation) {
        AnnotationInfo info = new AnnotationInfo();
        info.setAnnotationId(annotation.getId());
        info.setSelectedText(annotation.getSelectedText());
        info.setStartPosition(annotation.getStartPosition());
        info.setEndPosition(annotation.getEndPosition());
        info.setContextBefore(annotation.getContextBefore());
        info.setContextAfter(annotation.getContextAfter());
        info.setHighlightColor(annotation.getHighlightColor());
        info.setAnnotationNote(annotation.getAnnotationNote());

        // Map vocabulary info
        if (annotation.getVocabulary() != null) {
            info.setVocabulary(mapToVocabularyInfo(annotation.getVocabulary(), annotation.getWordDefinition()));
        }

        return info;
    }

    private VocabularyInfo mapToVocabularyInfo(Vocabulary vocabulary, WordDefinition definition) {
        VocabularyInfo info = new VocabularyInfo();
        info.setVocabularyId(vocabulary.getId());
        info.setWord(vocabulary.getWord());
        info.setPronunciationIPA(vocabulary.getPronunciationIpa());
        info.setWordType(vocabulary.getWordType());
        info.setDifficultyLevel(vocabulary.getDifficultyLevel());

        // Map definition info if available
        if (definition != null) {
            info.setVietnameseMeaning(definition.getDefinitionVietnamese());
            info.setEnglishDefinition(definition.getDefinitionEnglish());
            info.setExampleSentence(definition.getExampleSentence());
        }
        return info;
    }
}


package com.longtn.vocab.mapper;

import com.longtn.vocab.dtos.response.CreateAnnotationResponse;
import com.longtn.vocab.model.TextAnnotation;
import com.longtn.vocab.model.Vocabulary;
import org.springframework.stereotype.Component;

@Component
public class AnnotationMapper {
    CreateAnnotationResponse mapToCreateAnnotationResponse(TextAnnotation annotation) {
        Vocabulary vocabulary = annotation.getVocabulary();

        CreateAnnotationResponse response = new CreateAnnotationResponse();
        response.setAnnotationId(annotation.getId());
        response.setVocabularyId(vocabulary.getId());
        response.setSelectedText(annotation.getSelectedText());
        response.setStartPosition(annotation.getStartPosition());
        response.setEndPosition(annotation.getEndPosition());
        response.setHighlightColor(annotation.getHighlightColor());
        response.setCreatedAt(annotation.getAnnotationTimestamp());
        response.setIsNewVocabulary(annotation.getFirstEncounter());
        response.setSessionNewWordsCount(0);

        response.setVocabulary(null);


        return null;
    }
}

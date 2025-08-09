package com.longtn.vocab.service;

import com.longtn.vocab.dtos.request.CreateAnnotationRequest;
import com.longtn.vocab.dtos.response.AnnotationBySessionIdResponse;
import com.longtn.vocab.dtos.response.AnnotationInfo;
import com.longtn.vocab.dtos.response.CreateAnnotationResponse;
import com.longtn.vocab.exception.ValidationException;

import java.util.List;

public interface TextAnnotationService {
    CreateAnnotationResponse createAnnotation(CreateAnnotationRequest request) throws ValidationException;
    void deleteAnnotation(Long annotationId);
    List<AnnotationInfo> getSessionAnnotations(Long sessionId);
}

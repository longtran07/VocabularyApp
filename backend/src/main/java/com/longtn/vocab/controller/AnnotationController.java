package com.longtn.vocab.controller;

import com.longtn.vocab.common.ConstantResponse;
import com.longtn.vocab.dtos.ApiResponse;
import com.longtn.vocab.dtos.request.CreateAnnotationRequest;
import com.longtn.vocab.dtos.response.AnnotationInfo;
import com.longtn.vocab.dtos.response.CreateAnnotationResponse;
import com.longtn.vocab.model.TextAnnotation;
import com.longtn.vocab.service.TextAnnotationService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/annotations")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class AnnotationController {

    TextAnnotationService annotationService;

    @Operation(summary = "Create new annotation")
    @PostMapping("")
    public ApiResponse<CreateAnnotationResponse> createAnnotation(
            @RequestBody CreateAnnotationRequest request
    ) {
        CreateAnnotationResponse response = annotationService.createAnnotation(request);
        return new ApiResponse<>(ConstantResponse.SUCCESS,response);
    }

    @GetMapping("/sessions/{sessionId}")
    @Operation(summary = "Get all annotations for a session")
    public ApiResponse<List<AnnotationInfo>> getSessionAnnotations(
            @PathVariable Long sessionId) {

        List<AnnotationInfo> annotations = annotationService.getSessionAnnotations(sessionId);
        return new ApiResponse<>(ConstantResponse.SUCCESS, annotations);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete annotation")
    public ApiResponse<Long> deleteAnnotation(
            @PathVariable Long id) {
        annotationService.deleteAnnotation(id);
        return new ApiResponse<>(ConstantResponse.SUCCESS, id);
    }
}

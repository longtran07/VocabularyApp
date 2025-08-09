package com.longtn.vocab.controller;

import com.longtn.vocab.common.ConstantResponse;
import com.longtn.vocab.dtos.ApiResponse;
import com.longtn.vocab.dtos.request.CreateSessionRequest;
import com.longtn.vocab.dtos.response.SessionInfo;
import com.longtn.vocab.dtos.response.SessionDetailResponse;
import com.longtn.vocab.mapper.SessionMapper;
import com.longtn.vocab.model.ReadingSession;
import com.longtn.vocab.model.TextAnnotation;
import com.longtn.vocab.repository.ReadingSessionRepository;
import com.longtn.vocab.repository.TextAnnotationRepository;
import com.longtn.vocab.service.SessionService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {
    @Autowired
    private SessionService sessionService;

    @Autowired
    private ReadingSessionRepository sessionRepository;

    @Autowired
    private TextAnnotationRepository annotationRepository;

    @Autowired
    private SessionMapper sessionMapper;

    @PostMapping("/create")
    public @ResponseBody ApiResponse<SessionInfo> createSession
            (@RequestBody CreateSessionRequest request) {
        Long userId = 1L;
        SessionInfo response = sessionService.createSession(userId, request);
        return new ApiResponse<>(ConstantResponse.SUCCESS, response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get session detail with annotations")
    public ApiResponse<SessionDetailResponse> getSessionDetail(@PathVariable Long id) {

        // Load session
        ReadingSession session = sessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        // Load annotations with vocabulary and definitions
        List<TextAnnotation> annotations = annotationRepository.findBySessionIdWithVocabularyOrderByPosition(id);

        // Map to response
        SessionDetailResponse response = sessionMapper.mapToDetailResponse(session, annotations);

        return new ApiResponse(ConstantResponse.SUCCESS, response);
    }
}

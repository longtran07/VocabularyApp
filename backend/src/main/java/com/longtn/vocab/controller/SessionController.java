package com.longtn.vocab.controller;

import com.longtn.vocab.common.ConstantResponse;
import com.longtn.vocab.dtos.ApiResponse;
import com.longtn.vocab.dtos.request.CreateSessionRequest;
import com.longtn.vocab.dtos.request.FinalizeSessionRequestDTO;
import com.longtn.vocab.dtos.response.*;
import com.longtn.vocab.service.SessionService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {
    @Autowired
    private SessionService sessionService;

    @PostMapping("")
    public @ResponseBody ApiResponse<SessionInfo> createSession
            (@Valid @RequestBody CreateSessionRequest request) {
        Long userId = 1L;
        SessionInfo response = sessionService.createSession(userId, request);
        return new ApiResponse<>(ConstantResponse.SUCCESS, response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get session detail with annotations")
    public ApiResponse<SessionDetailResponse> getSessionDetail(@PathVariable Long id) {
        SessionDetailResponse response = sessionService.getSessionDetail(id);
        return new ApiResponse(ConstantResponse.SUCCESS, response);
    }

    @GetMapping("/{id}/words")
    public ApiResponse<SessionWordsResponseDTO> getSessionWords(
            @PathVariable Long id) {
        return sessionService.getSessionWords(id);
    }

    // API 2: Finalize Session
    @PutMapping("/{id}/finalize")
    public ApiResponse<FinalizeSessionResponseDTO> finalizeSession(
            @PathVariable Long id,
            @RequestBody FinalizeSessionRequestDTO request) {

        return sessionService.finalizeSession(id, request);
    }

    // API 3: Get Full Session
    @GetMapping("/{id}/full")
    public ApiResponse<FullSessionResponseDTO> getFullSession(
            @PathVariable Long id) {
        return sessionService.getFullSession(id);
    }

}

package com.longtn.vocab.controller;

import com.longtn.vocab.common.ConstantResponse;
import com.longtn.vocab.dtos.ApiResponse;
import com.longtn.vocab.dtos.request.CreateSessionRequest;
import com.longtn.vocab.dtos.response.SessionInfo;
import com.longtn.vocab.dtos.response.SessionDetailResponse;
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
}

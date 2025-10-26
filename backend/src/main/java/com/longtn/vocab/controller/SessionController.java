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
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @PutMapping("/{id}/finalize")
    public ApiResponse<FinalizeSessionResponseDTO> finalizeSession(
            @PathVariable Long id,
            @RequestBody FinalizeSessionRequestDTO request) {

        return sessionService.finalizeSession(id, request);
    }

    @GetMapping("/{id}/full")
    public ApiResponse<FullSessionResponseDTO> getFullSession(
            @PathVariable Long id) {
        return sessionService.getFullSession(id);
    }

    @GetMapping("/search")
    public ApiResponse<Page<SessionInfo>>listReadingHistory (
            @RequestParam( name = "page", required = false) int page,
            @RequestParam( name = "size", required = false) int size,
            @RequestParam( name = "content", required = false) String content,
            @RequestParam( name = "dateRange", required = false) String dateRange,
            @RequestParam( name = "startDate", required = false) String startDate,
            @RequestParam( name = "endDate", required = false) String endDate,
            @RequestParam( name = "newWordCount", required = false) Integer wordCount,
            @RequestParam( name = "tags", required = false) List<String> tags,
            @RequestParam( name = "sourceType", required = false) List<String> sourceType
            ){
        try{
            return sessionService.listReadingHistory(page, size,content, dateRange,startDate,endDate,wordCount,tags,sourceType);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

}

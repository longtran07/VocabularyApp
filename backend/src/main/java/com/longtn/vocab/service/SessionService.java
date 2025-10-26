package com.longtn.vocab.service;

import com.longtn.vocab.dtos.ApiResponse;
import com.longtn.vocab.dtos.request.CreateSessionRequest;
import com.longtn.vocab.dtos.request.FinalizeSessionRequestDTO;
import com.longtn.vocab.dtos.response.*;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SessionService {
    SessionInfo createSession(Long userId, CreateSessionRequest request);

    SessionDetailResponse getSessionDetail(Long sessionId);

    ApiResponse<SessionWordsResponseDTO> getSessionWords(Long sessionId);

    ApiResponse<FinalizeSessionResponseDTO> finalizeSession(Long sessionId,
                                                            FinalizeSessionRequestDTO request);
    ApiResponse<FullSessionResponseDTO> getFullSession(Long sessionId);

    ApiResponse<Page<SessionInfo>> listReadingHistory(int page, int size , String content, String dateRange, String startDate, String endDate, Integer newCount, List<String> tags, List<String> sourceType);

}

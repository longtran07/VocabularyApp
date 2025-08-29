package com.longtn.vocab.service;

import com.longtn.vocab.dtos.request.CreateSessionRequest;
import com.longtn.vocab.dtos.response.SessionDetailResponse;
import com.longtn.vocab.dtos.response.SessionInfo;

public interface SessionService {
    SessionInfo createSession(Long userId, CreateSessionRequest request);

    SessionDetailResponse getSessionDetail(Long sessionId);

}

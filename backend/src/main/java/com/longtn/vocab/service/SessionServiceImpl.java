package com.longtn.vocab.service;

import com.longtn.vocab.dtos.request.CreateSessionRequest;
import com.longtn.vocab.dtos.response.SessionInfo;
import com.longtn.vocab.model.ReadingSession;
import com.longtn.vocab.repository.ReadingSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class SessionServiceImpl implements SessionService {
    @Autowired
    private ReadingSessionRepository readingSessionRepository;

    @Override
    public SessionInfo createSession(Long userId, CreateSessionRequest request) {
        ReadingSession session = new ReadingSession();
        session.setUserId(userId);
        session.setTitle(request.getTitle());
        session.setOriginalText(request.getOriginalText());
        session.setSessionDate(LocalDate.now());
        session.setTextSource(request.getTextSource() != null ? request.getTextSource() : "manual");
        session.setNotes(request.getNotes());
        session.setCreatedAt(LocalDateTime.now());
        // Đếm số từ
        int wordCount = (request.getOriginalText() == null || request.getOriginalText().isBlank()) ? 0 : request.getOriginalText().trim().split("\\s+").length;
        session.setTotalWordCount(wordCount);

        session.setNewWordsCount(0);           // Will increment when annotations added
        session.setEstimatedDifficulty(1);     // Default
        session.setSessionDate(LocalDate.now());
        session.setTextLanguage("en");

        // Các trường mặc định khác giữ nguyên
        ReadingSession saved = readingSessionRepository.save(session);

        SessionInfo resp = new SessionInfo();
        resp.setId(saved.getId());
        resp.setTitle(saved.getTitle());
        resp.setTotalWordCount(saved.getTotalWordCount());
        resp.setNewWordsCount(saved.getNewWordsCount());
        resp.setEstimatedDifficulty(saved.getEstimatedDifficulty());
        resp.setSessionDate(saved.getSessionDate());
        resp.setCreatedAt(saved.getCreatedAt());
        resp.setTextSource(saved.getTextSource());
        resp.setNotes(saved.getNotes());
        return resp;
    }
}

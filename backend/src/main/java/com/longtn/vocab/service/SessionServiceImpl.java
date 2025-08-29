package com.longtn.vocab.service;

import com.longtn.vocab.common.SessionStatus;
import com.longtn.vocab.dtos.request.CreateSessionRequest;
import com.longtn.vocab.dtos.response.SessionDetailResponse;
import com.longtn.vocab.dtos.response.SessionInfo;
import com.longtn.vocab.exception.UserNotFoundException;
import com.longtn.vocab.mapper.SessionMapper;
import com.longtn.vocab.model.ReadingSession;
import com.longtn.vocab.model.TextAnnotation;
import com.longtn.vocab.model.User;
import com.longtn.vocab.repository.ReadingSessionRepository;
import com.longtn.vocab.repository.TextAnnotationRepository;
import com.longtn.vocab.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SessionServiceImpl implements SessionService {
    @Autowired
    private ReadingSessionRepository readingSessionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TextAnnotationRepository annotationRepository;

    @Autowired
    private SessionMapper sessionMapper;

    @Override
    public SessionInfo createSession(Long userId, CreateSessionRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));

        String processedText = validateAndProcessText(request.getOriginalText());
        ReadingSession session = new ReadingSession();
        session.setUser(user);
        session.setOriginalText(processedText);

        // Fix: Auto generate title
        session.setTitle(generateTitle(request.getTitle(), processedText));

        session.setTotalWordCount(countWords(processedText));
        session.setNewWordsCount(0);
        session.setEstimatedDifficulty(1);
        session.setSessionDate(LocalDate.now());
        session.setTextLanguage("en");

        session.setStatus(SessionStatus.DRAFT);

        ReadingSession saved = readingSessionRepository.save(session);
        return sessionMapper.mapToSessionInfo(saved);
    }

    @Override
    public SessionDetailResponse getSessionDetail(Long sessionId) {
        // Load session
        ReadingSession session = readingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        // Load annotations with vocabulary and definitions
        List<TextAnnotation> annotations = annotationRepository.findBySessionIdWithVocabularyOrderByPosition(sessionId);

        // Map to response
        return sessionMapper.mapToDetailResponse(session, annotations);

    }

    private String validateAndProcessText(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Text content cannot be empty");
        }

        String processed = text.trim();
        if (processed.length() < 10) {
            throw new IllegalArgumentException("Text too short (minimum 10 characters)");
        }

        return processed;
    }

    private int countWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        // Handle multiple spaces và basic cleanup
        return text.trim().replaceAll("\\s+", " ").split(" ").length;
    }

    private String generateTitle(String userTitle, String text) {
        // Nếu user cung cấp title
        if (userTitle != null && !userTitle.trim().isEmpty()) {
            return userTitle.trim();
        }

        // Auto-generate từ content
        String firstLine = text.split("\\r?\\n")[0]; // Handle both \n và \r\n
        if (firstLine.length() > 50) {
            return firstLine.substring(0, 47) + "...";
        }
        return firstLine;
    }
}

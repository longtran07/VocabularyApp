package com.longtn.vocab.service;

import com.longtn.vocab.common.ConstantResponse;
import com.longtn.vocab.common.SessionStatus;
import com.longtn.vocab.dtos.ApiResponse;
import com.longtn.vocab.dtos.request.CreateSessionRequest;
import com.longtn.vocab.dtos.request.FinalizeSessionRequestDTO;
import com.longtn.vocab.dtos.response.*;
import com.longtn.vocab.exception.UserNotFoundException;
import com.longtn.vocab.mapper.SessionMapper;
import com.longtn.vocab.model.ReadingSession;
import com.longtn.vocab.model.TextAnnotation;
import com.longtn.vocab.model.User;
import com.longtn.vocab.repository.ReadingSessionRepository;
import com.longtn.vocab.repository.TextAnnotationRepository;
import com.longtn.vocab.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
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

    public ApiResponse<SessionWordsResponseDTO> getSessionWords(Long sessionId) {
        try {
            // Validate session exists
            ReadingSession session = readingSessionRepository.findById(sessionId)
                    .orElseThrow(() -> new RuntimeException("Session not found"));

            // Get words list
            List<SessionWordsResponseDTO.SessionWordDTO> words =
                    annotationRepository.findWordsBySessionId(sessionId);

            // Get total count
            Integer totalWords = annotationRepository.countWordsBySessionId(sessionId);

            SessionWordsResponseDTO response = new SessionWordsResponseDTO();
            response.setSessionId(sessionId);
            response.setTotalWords(totalWords);
            response.setWords(words);

            return new ApiResponse<>(ConstantResponse.SUCCESS,response);

        } catch (Exception e) {
            e.printStackTrace();
            return new ApiResponse<>(ConstantResponse.ERROR,null);
        }
    }

    @Override
    public ApiResponse<FinalizeSessionResponseDTO> finalizeSession(Long sessionId, FinalizeSessionRequestDTO request) {
        try {
            // Find and validate session
            ReadingSession session = readingSessionRepository.findById(sessionId)
                    .orElseThrow(() -> new RuntimeException("Session not found with id: " + sessionId));

            // Count words in session
            Integer wordCount = annotationRepository.countWordsBySessionId(sessionId);

            // Update session fields
            session.setTitle(request.getTitle());
            session.setTags(request.getTags() != null ? String.join(",", request.getTags()) : null);
            session.setNotes(request.getNotes());
            session.setEstimatedDifficulty(request.getEstimatedDifficulty());
            session.setCompletedAt(LocalDateTime.now());
            session.setFinalWordCount(wordCount);
            session.setStatus(SessionStatus.COMPLETED);

            // Save updated session
            ReadingSession savedSession = readingSessionRepository.save(session);

            // Calculate reading time (200 words per minute)
            Integer estimatedTime = session.getTotalWordCount() != null ?
                    (int) Math.ceil(session.getTotalWordCount() / 200.0) : 0;

            // Build response
            FinalizeSessionResponseDTO response = new FinalizeSessionResponseDTO();
            response.setSessionId(savedSession.getId());
            response.setFinalTitle(savedSession.getTitle());
            response.setWordsSaved(wordCount);
            response.setEstimatedReadingTime(estimatedTime);
            response.setCompletedAt(savedSession.getCompletedAt());

            return new ApiResponse<>(ConstantResponse.SUCCESS,response);

        } catch (Exception e) {
            e.printStackTrace();
            return new ApiResponse<>(ConstantResponse.ERROR,null);
        }
    }

    @Override
    public ApiResponse<FullSessionResponseDTO> getFullSession(Long sessionId) {
        try {
            // Get session info
            ReadingSession session = readingSessionRepository.findById(sessionId)
                    .orElseThrow(() -> new RuntimeException("Session not found with id: " + sessionId));

            // Get annotations
            List<FullSessionResponseDTO.AnnotationDTO> annotations =
                    annotationRepository.findAnnotationsBySessionId(sessionId);

            // Get statistics
            Integer wordCount = annotationRepository.countWordsBySessionId(sessionId);
            Double avgDifficulty = annotationRepository.getAverageDifficultyBySessionId(sessionId);
            Integer estimatedTime = session.getTotalWordCount() != null ?
                    (int) Math.ceil(session.getTotalWordCount() / 200.0) : 0;

            // Build session info
            FullSessionResponseDTO.SessionInfoDTO sessionInfo = new FullSessionResponseDTO.SessionInfoDTO();
            sessionInfo.setId(session.getId());
            sessionInfo.setTitle(session.getTitle());
            sessionInfo.setOriginalText(session.getOriginalText());
            sessionInfo.setTags(session.getTags() != null && !session.getTags().isEmpty() ?
                    Arrays.asList(session.getTags().split(",")) : Collections.emptyList());
            sessionInfo.setNotes(session.getNotes());
            sessionInfo.setEstimatedDifficulty(session.getEstimatedDifficulty());
            sessionInfo.setCreatedAt(session.getCreatedAt());
            sessionInfo.setCompletedAt(session.getCompletedAt());

            // Build statistics
            FullSessionResponseDTO.SessionStatisticsDTO statistics = new FullSessionResponseDTO.SessionStatisticsDTO();
            statistics.setTotalWordCount(session.getTotalWordCount());
            statistics.setNewWordsCount(wordCount);
            statistics.setEstimatedReadingTime(estimatedTime);
            statistics.setAverageDifficulty(avgDifficulty != null ? avgDifficulty.intValue() : 0);

            // Build response
            FullSessionResponseDTO response = new FullSessionResponseDTO();
            response.setSession(sessionInfo);
            response.setAnnotations(annotations);
            response.setStatistics(statistics);

            return new ApiResponse<>(ConstantResponse.SUCCESS,response);

        } catch (Exception e) {
            e.printStackTrace();
            return new ApiResponse<>(ConstantResponse.ERROR,null);
        }
    }

    @Override
    public ApiResponse<Page<SessionInfo>> listReadingHistory(int page,int size,String content, String dateRange,String startDate, String endDate, Integer newCount, List<String> tags, List<String> sourceType) {
        try{
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDateTime start = null;
            LocalDateTime end = null;
            LocalDate today = LocalDate.now();

            switch (dateRange) {
                case "TODAY" -> {
                    start = today.atStartOfDay();
                    end = today.atTime(23, 59, 59);
                }
                case "THISWEEK" -> {
                    start = today.with(DayOfWeek.MONDAY).atStartOfDay();
                    end = start.plusDays(6).with(LocalTime.of(23, 59, 59));
                }
                case "THISMONTH" -> {
                    start = today.withDayOfMonth(1).atStartOfDay();
                    end = today.withDayOfMonth(today.lengthOfMonth()).atTime(23, 59, 59);
                }
                case null, default -> {
                    if(startDate != null && !startDate.isEmpty()) {
                        start = LocalDate.parse(startDate, formatter).atStartOfDay();
                    }
                    if(endDate != null && !startDate.isEmpty()) {
                        end = LocalDate.parse(endDate, formatter).atTime(23,59,59);
                    }
                }
            }
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
            Page<ReadingSession > readingSessionPage = readingSessionRepository.listReadingHistory(
                    content,start,end, newCount, tags,sourceType,pageable);
            Page<SessionInfo >  sessionInfoPage = readingSessionPage.map(
                    session -> {
                        SessionInfo info = new SessionInfo();
                        info.setId(session.getId());
                        info.setTitle(session.getTitle());
                        info.setSessionDate(session.getSessionDate());
                        info.setNotes(session.getNotes());
                        info.setCreatedAt(session.getCreatedAt());
                        info.setNewWordsCount(session.getNewWordsCount());
                        info.setIsEditable(session.isEditable());
                        return info;
                    }
            );

            return new ApiResponse<>(ConstantResponse.SUCCESS,sessionInfoPage);
        }catch (Exception e){
            e.printStackTrace();
            return  new ApiResponse<>(ConstantResponse.ERROR,null);
        }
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

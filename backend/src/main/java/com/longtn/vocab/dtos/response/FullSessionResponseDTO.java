package com.longtn.vocab.dtos.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FullSessionResponseDTO {
    private SessionInfoDTO session;
    private List<AnnotationDTO> annotations;
    private SessionStatisticsDTO statistics;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SessionInfoDTO {
        private Long id;
        private String title;
        private String originalText;
        private List<String> tags;
        private String notes;
        private Integer estimatedDifficulty;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdAt;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime completedAt;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AnnotationDTO {
        private Integer startPosition;
        private Integer endPosition;
        private String selectedText;
        private String word;
        private String pronunciationIpa;
        private String vietnameseMeaning;
        private String highlightColor;
        private Integer personalDifficulty;
        private Long annotationId;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SessionStatisticsDTO {
        private Integer totalWordCount;
        private Integer newWordsCount;
        private Integer estimatedReadingTime;
        private Integer averageDifficulty;
    }
}
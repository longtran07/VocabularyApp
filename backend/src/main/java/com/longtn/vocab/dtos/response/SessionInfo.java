package com.longtn.vocab.dtos.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "Reading session basic information")
public class SessionInfo {

    @Schema(description = "Session ID", example = "123")
    private Long id;

    @Schema(description = "Session title", example = "Climate Change Article")
    private String title;

    @Schema(description = "Original text content")
    private String originalText;

    @Schema(description = "Text source", example = "web")
    private String textSource;

    @Schema(description = "Text language", example = "en")
    private String textLanguage;

    @Schema(description = "Total word count in text", example = "245")
    private Integer totalWordCount;

    @Schema(description = "Number of new words annotated", example = "3")
    private Integer newWordsCount;

    @Schema(description = "Estimated difficulty level 1-5", example = "2")
    private Integer estimatedDifficulty;

    @Schema(description = "Reading duration in minutes", example = "14")
    private Integer readingDurationMinutes;

    @Schema(description = "Session date", example = "2025-08-07")
    private LocalDate sessionDate;

    @Schema(description = "Session notes", example = "IELTS practice")
    private String notes;

    @Schema(description = "Tags comma separated", example = "ielts,environment")
    private String tags;

    @Schema(description = "Session created timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Session last updated timestamp")
    private LocalDateTime updatedAt;
}


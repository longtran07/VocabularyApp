package com.longtn.vocab.dtos.response;

import com.longtn.vocab.common.SessionStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "Reading session basic information")
public class SessionInfo {
    private Long id;
    private String title;
    private SessionStatus status;
    private Boolean isEditable;
    private Integer totalWordCount;
    private Integer newWordsCount;
    private LocalDate sessionDate;
    private LocalDateTime createdAt;
    private String notes;
}


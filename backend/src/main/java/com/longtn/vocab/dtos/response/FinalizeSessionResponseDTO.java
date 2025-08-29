package com.longtn.vocab.dtos.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FinalizeSessionResponseDTO {
    private Long sessionId;
    private String finalTitle;
    private Integer wordsSaved;
    private Integer estimatedReadingTime; // in minutes

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completedAt;
}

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
public class SessionWordsResponseDTO {
    private Long sessionId;
    private Integer totalWords;
    private List<SessionWordDTO> words;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SessionWordDTO {
        private Long vocabularyId;
        private String word;
        private String vietnameseMeaning;
        private String pronunciationIpa;
        private Integer personalDifficulty; // 1-5 scale

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime addedAt;

        private Long annotationId; // để có thể delete
    }
}


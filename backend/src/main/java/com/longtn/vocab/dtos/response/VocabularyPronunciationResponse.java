package com.longtn.vocab.dtos.response;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VocabularyPronunciationResponse {
    private Long vocabularyId;
    private String word;
    private String ipa;
    private String simple;
    private String audioUrl;
    private boolean ttsAvailable;
}

package com.longtn.vocab.dtos.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Vocabulary word information")
public class VocabularyInfo {

    @Schema(description = "Vocabulary ID", example = "789")
    private Long vocabularyId;

    @Schema(description = "Word text", example = "phenomenon")
    private String word;

    @Schema(description = "IPA pronunciation", example = "/fəˈnɒmɪnən/")
    private String pronunciationIPA;

    @Schema(description = "Vietnamese meaning", example = "hiện tượng")
    private String vietnameseMeaning;

    @Schema(description = "English definition (optional)")
    private String englishDefinition;

    @Schema(description = "Example sentence (optional)")
    private String exampleSentence;

    @Schema(description = "Word type", example = "noun")
    private String wordType;

    @Schema(description = "Difficulty level 1-5", example = "3")
    private Integer difficultyLevel;
}


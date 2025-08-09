package com.longtn.vocab.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class VocabularySearchItem {
    private Long vocabularyId;
    private String word;
    private String wordType;
    private String primaryMeaning;
    private List<String> allMeanings;
    private String pronunciationIpa;
    private Integer difficultyLevel;
    private Integer totalOccurrences;
}

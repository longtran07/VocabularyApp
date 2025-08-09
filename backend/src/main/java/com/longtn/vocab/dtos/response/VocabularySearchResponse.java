package com.longtn.vocab.dtos.response;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VocabularySearchResponse {
    private boolean exists;
    private String query;
    private List<VocabularySearchItem> results;
    private int totalFound;
}

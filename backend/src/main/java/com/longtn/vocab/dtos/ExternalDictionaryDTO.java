package com.longtn.vocab.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalDictionaryDTO {
    private String word;
    private String ipa;
    private String audioUrl;
    private List<ExternalDefinition> definitions;
}

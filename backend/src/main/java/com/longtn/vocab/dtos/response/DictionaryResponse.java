package com.longtn.vocab.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DictionaryResponse {
    private String word;
    private String ipa;
    private String audioUrl;
    private List<Definition> definitions;

    @Data @AllArgsConstructor
    @Builder
    public static class Definition {
        private String meaningVi;
        private String partOfSpeech;
        private List<Example> examples;
    }
    @Data @AllArgsConstructor
    public static class Example {
        private String en;
        private String vi;
    }
}

package com.longtn.vocab.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalDefinition {
    private String meaningVi;
    private String meaningEn;
    private String pos; // part of speech
    private String exampleEn;
    private String exampleVi;
}

package com.longtn.vocab.dtos.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FinalizeSessionRequestDTO {
    private String title;
    private List<String> tags; // ["IELTS", "Business", "Academic"]
    private String notes;
    private Integer estimatedDifficulty; // 1-5 scale
}
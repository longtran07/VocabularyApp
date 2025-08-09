package com.longtn.vocab.dtos.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request to create new reading session")
public class CreateSessionRequest {
    @Schema(description = "Text content to read", example = "Climate change is becoming...")
    @NotBlank(message = "Original text cannot be empty")
    @Size(min = 10, message = "Text must be at least 10 characters")
    private String originalText;
    @Schema(description = "Session title", example = "Climate Change Article")
    @Size(max = 200, message = "Title cannot exceed 200 characters")
    private String title;  // Optional

    @Schema(description = "Source of text", example = "manual", allowableValues = {"manual", "pdf", "web", "book"})
    private String textSource = "manual";  // Optional

    @Schema(description = "Personal notes about this session", example = "IELTS practice material")
    private String notes;  // Optional
}

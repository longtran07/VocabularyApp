package com.longtn.vocab.dtos.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import jakarta.validation.constraints.*;

@Data
@Schema(description = "Request to create new Annotation in a reading session")
public class CreateAnnotationRequest {
    @NotNull(message = "Session ID is required")
    private Long sessionId;

    @NotBlank(message = "Selected text cannot be blank")
    @Size(max = 200, message = "Selected text too long")
    private String selectedText;

    @NotNull(message = "Start position is required")
    @Min(value = 0, message = "Start position must be non-negative")
    private Integer startPosition;

    @NotNull(message = "End position is required")
    @Min(value = 0, message = "End position must be non-negative")
    private Integer endPosition;

    @NotBlank(message = "Vietnamese meaning is required")
    @Size(max = 1000, message = "Vietnamese meaning too long")
    private String vietnameseMeaning;

    @Size(max = 200, message = "IPA too long")
    private String ipa;

    @Size(max = 1000, message = "Note too long")
    private String note;
}

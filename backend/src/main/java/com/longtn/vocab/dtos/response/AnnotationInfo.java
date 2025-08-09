package com.longtn.vocab.dtos.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "Word annotation information")
public class AnnotationInfo {

    @Schema(description = "Annotation ID", example = "456")
    private Long annotationId;

    @Schema(description = "Selected text", example = "phenomenon")
    private String selectedText;

    @Schema(description = "Start position in text", example = "23")
    private Integer startPosition;

    @Schema(description = "End position in text", example = "33")
    private Integer endPosition;

    @Schema(description = "Context before selected text", example = "Climate change is a ")
    private String contextBefore;

    @Schema(description = "Context after selected text", example = " that affects global")
    private String contextAfter;

    @Schema(description = "Highlight color", example = "yellow")
    private String highlightColor;

    @Schema(description = "Personal difficulty rating 1-5", example = "3")
    private Integer personalDifficulty;

    @Schema(description = "Personal annotation note", example = "Từ hay gặp IELTS")
    private String annotationNote;

    @Schema(description = "Vocabulary information")
    private VocabularyInfo vocabulary;
}

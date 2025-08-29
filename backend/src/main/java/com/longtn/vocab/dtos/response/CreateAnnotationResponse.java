package com.longtn.vocab.dtos.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "Response after creating a new annotation")
public class CreateAnnotationResponse {

    @Schema(description = "ID của annotation", example = "456")
    private Long annotationId;

    @Schema(description = "ID của từ vựng liên kết", example = "789")
    private Long vocabularyId;

    private Long wordDefinitionId;

    @Schema(description = "Text được highlight", example = "phenomenon")
    private String selectedText;

    @Schema(description = "Vị trí bắt đầu", example = "23")
    private Integer startPosition;

    @Schema(description = "Vị trí kết thúc", example = "33")
    private Integer endPosition;

    @Schema(description = "Màu highlight", example = "yellow")
    private String highlightColor;

    @Schema(description = "Có phải từ mới đối với user trong session này không", example = "true")
    private Boolean isNewVocabulary;

    @Schema(description = "Số lượng từ mới user đã gặp trong session này", example = "3")
    private Integer sessionNewWordsCount;

    @Schema(description = "Thông tin chi tiết của vocabulary liên quan")
    private VocabularyInfo vocabulary;

    @Schema(description = "Thời gian annotation được tạo", example = "2025-08-08T15:35:00")
    private LocalDateTime createdAt;

}


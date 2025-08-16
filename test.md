"public class CreateSessionRequest {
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
}" "@Data
@Schema(description = "Request to create new Annotation in a reading session")
public class CreateAnnotationRequest {

    @Schema(description = "Session ID (must exist in reading_sessions table)", example = "123")
    @NotNull(message = "Session ID cannot be null")
    private Long sessionId;

    @Schema(description = "Selected text (1-100 chars, only letters and spaces)", example = "environment protection")
    @NotBlank(message = "Selected text is required")
    @Size(min = 1, max = 100, message = "Selected text must be between 1 and 100 characters")
    @Pattern(regexp = "^[A-Za-z ]+$", message = "Selected text can only contain letters and spaces")
    private String selectedText;

    @Schema(description = "Start position (>= 0, < fullText.length())", example = "15")
    @NotNull(message = "Start position is required")
    @Min(value = 0, message = "Start position must be >= 0")
    private Integer startPosition;

    @Schema(description = "End position (> startPosition, <= fullText.length())", example = "35")
    @NotNull(message = "End position is required")
    @Min(value = 1, message = "End position must be > start position")
    private Integer endPosition;

    @Schema(description = "Full text of the reading session, used to extract context", example = "This is the full passage text...")
    @NotBlank(message = "Full text is required")
    private String fullText;

    @Schema(description = "Vietnamese meaning (cannot be empty)", example = "Bảo vệ môi trường")
    @NotBlank(message = "Vietnamese meaning is required")
    private String vietnameseMeaning;

    @Schema(description = "IPA pronunciation (optional)", example = "/ɪnˌvaɪ.rənˈmen.təl/")
    private String ipa;

    @Schema(description = "Personal note (optional)", example = "Từ này hay gặp trong bài IELTS Reading")
    private String note;
}" 
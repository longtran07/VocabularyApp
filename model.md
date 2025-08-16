
@Table(name = "reading_sessions",
indexes = {
@Index(name = "idx_reading_sessions_title", columnList = "title"),
@Index(name = "idx_reading_sessions_user_date", columnList = "user_id, session_date")
}
)
public class ReadingSession {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)  // ← FIX chính ở đây
    private User user;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Lob
    @Column(name = "original_text", nullable = false)
    private String originalText;

    @Column(name = "text_source", length = 100)
    private String textSource;

    @Column(name = "text_language", length = 10)
    private String textLanguage = "en";

    @Column(name = "total_word_count")
    private Integer totalWordCount = 0;

    @Column(name = "new_words_count")
    private Integer newWordsCount = 0;

    @Column(name = "estimated_difficulty")
    private Integer estimatedDifficulty = 1;

    @Column(name = "reading_duration_minutes")
    private Integer readingDurationMinutes;

    @Column(name = "session_date")
    private LocalDate sessionDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "notes")
    private String notes;

    @Column(name = "tags", length = 500)
    private String tags;

    @OneToMany(mappedBy = "readingSession", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<TextAnnotation> annotations;
}

@Data
@Entity
@Table(name = "text_annotations",
uniqueConstraints = {
@UniqueConstraint(columnNames = {"reading_session_id", "start_position", "end_position"},
name = "unique_session_position")
},
indexes = {
@Index(name = "idx_annotations_session", columnList = "reading_session_id"),
@Index(name = "idx_annotations_vocabulary", columnList = "vocabulary_id"),
@Index(name = "idx_annotations_position", columnList = "start_position, end_position"),
@Index(name = "idx_annotations_color", columnList = "highlight_color")
}
)
public class TextAnnotation {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reading_session_id", nullable = false)
    @JsonIgnore
    private ReadingSession readingSession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vocabulary_id", nullable = false)
    @JsonIgnore
    private Vocabulary vocabulary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "word_definition_id")
    @JsonIgnore
    private WordDefinition wordDefinition;

    @Column(name = "start_position", nullable = false)
    private Integer startPosition;

    @Column(name = "end_position", nullable = false)
    private Integer endPosition;

    @Column(name = "selected_text", nullable = false, length = 200)
    private String selectedText;

    @Column(name = "context_before", length = 150)
    private String contextBefore;

    @Column(name = "context_after", length = 150)
    private String contextAfter;

    @Column(name = "sentence_context", columnDefinition = "text")
    private String sentenceContext;

    @Column(name = "paragraph_number")
    private Integer paragraphNumber;

    @Column(name = "annotation_note", columnDefinition = "text")
    private String annotationNote;

    @Column(name = "personal_difficulty")
    private Integer personalDifficulty;

    @Column(name = "highlight_color", length = 20)
    private String highlightColor = "yellow";

    @Column(name = "first_encounter")
    private Boolean firstEncounter = true;

    @Column(name = "confidence_level")
    private Integer confidenceLevel;

    @CreationTimestamp
    @Column(name = "annotation_timestamp", updatable = false)
    private LocalDateTime annotationTimestamp;

}


@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "vocabulary",
uniqueConstraints = {
@UniqueConstraint(columnNames = "word_lowercase", name = "unique_word_lowercase")
},
indexes = {
@Index(name = "idx_vocabulary_word_lower", columnList = "word_lowercase"),
@Index(name = "idx_vocabulary_cefr", columnList = "cefr_level"),
@Index(name = "idx_vocabulary_difficulty", columnList = "difficulty_level"),
@Index(name = "idx_vocabulary_frequency", columnList = "frequency_rank")
}
)
public class Vocabulary {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

    @Column(name = "word", nullable = false, length = 100)
    private String word;

    @Column(name = "word_lowercase", nullable = false, length = 100)
    private String wordLowercase;

    @Column(name = "word_type", length = 30)
    private String wordType;

    @Column(name = "word_family", length = 100)
    private String wordFamily;

    @Column(name = "pronunciation_ipa", length = 200)
    private String pronunciationIpa;

    @Column(name = "pronunciation_simple", length = 200)
    private String pronunciationSimple;

    @Column(name = "audio_url", length = 500)
    private String audioUrl;

    @Column(name = "difficulty_level")
    private Integer difficultyLevel = 1;

    @Column(name = "frequency_rank")
    private Integer frequencyRank;

    @Column(name = "cefr_level", length = 5)
    private String cefrLevel;

    @Column(name = "total_occurrences")
    private Integer totalOccurrences = 0;

    @Column(name = "first_encountered_date")
    private LocalDate firstEncounteredDate;

    @Column(name = "last_seen_date")
    private LocalDate lastSeenDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "vocabulary", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<WordDefinition> definitions = new ArrayList<>();

    @OneToMany(mappedBy = "vocabulary", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<TextAnnotation> textAnnotations = new ArrayList<>();

    // Chỉ giữ nếu có entity tương ứng:
    @OneToMany(mappedBy = "vocabulary", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<LearningProgress> learningProgresses = new ArrayList<>();

    @OneToMany(mappedBy = "vocabulary", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<ReviewItem> reviewItems = new ArrayList<>();
}

@Table(name = "word_definitions",
indexes = {
@Index(name = "idx_word_definitions_vocab", columnList = "vocabulary_id"),
@Index(name = "idx_word_definitions_primary", columnList = "is_primary")
}
)
public class WordDefinition {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vocabulary_id", nullable = false)
    @JsonIgnore
    private Vocabulary vocabulary;

    @Column(name = "definition_vietnamese", nullable = false)
    private String definitionVietnamese;

    @Column(name = "definition_english")
    private String definitionEnglish;

    @Column(name = "definition_type", length = 20)
    private String definitionType = "user";

    @Column(name = "part_of_speech", length = 30)
    private String partOfSpeech;

    @Column(name = "example_sentence")
    private String exampleSentence;

    @Column(name = "example_translation")
    private String exampleTranslation;

    @Column(name = "example_source", length = 100)
    private String exampleSource;

    @Column(name = "usage_note")
    private String usageNote;

    @Column(name = "synonyms", length = 300)
    private String synonyms;

    @Column(name = "antonyms", length = 300)
    private String antonyms;

    @Column(name = "is_primary")
    private Boolean isPrimary = false;

    @Column(name = "usage_frequency")
    private Integer usageFrequency = 1;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdByUser;

    @OneToMany(mappedBy = "wordDefinition", fetch = FetchType.LAZY)
    private List<TextAnnotation> annotations = new ArrayList<>();
}

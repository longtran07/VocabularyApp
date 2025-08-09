package com.longtn.vocab.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "text_annotations", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"reading_session_id", "vocabulary_id", "start_position"},
                name = "unique_session_word_position")
})
public class TextAnnotation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reading_session_id", nullable = false)
    private Long readingSessionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reading_session_id", referencedColumnName = "id", insertable = false, updatable = false)
    private ReadingSession readingSession;

    @Column(name = "vocabulary_id", nullable = false)
    private Long vocabularyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vocabulary_id", referencedColumnName = "id", insertable = false, updatable = false)
    private Vocabulary vocabulary;

    @Column(name = "word_definition_id")
    private Long wordDefinitionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "word_definition_id", referencedColumnName = "id", insertable = false, updatable = false)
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

    @Column(name = "highlight_color", length = 20, columnDefinition = "varchar(20) default 'yellow'")
    private String highlightColor = "yellow";

    @Column(name = "first_encounter", columnDefinition = "tinyint(1) default 1")
    private Boolean firstEncounter = true;

    @Column(name = "confidence_level")
    private Integer confidenceLevel;

    @CreationTimestamp
    @Column(name = "annotation_timestamp", columnDefinition = "timestamp default CURRENT_TIMESTAMP")
    private LocalDateTime annotationTimestamp;

    // Quan hệ với các bảng khác
}
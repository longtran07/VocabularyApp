package com.longtn.vocab.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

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
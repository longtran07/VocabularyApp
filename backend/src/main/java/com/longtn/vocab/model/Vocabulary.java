package com.longtn.vocab.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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


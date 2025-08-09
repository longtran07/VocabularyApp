package com.longtn.vocab.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "vocabulary", uniqueConstraints = {
        @UniqueConstraint(columnNames = "word_lowercase", name = "unique_word_lowercase")
})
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

    @Column(name = "difficulty_level", columnDefinition = "int default 1")
    private Integer difficultyLevel = 1;

    @Column(name = "frequency_rank")
    private Integer frequencyRank;

    @Column(name = "cefr_level", length = 5)
    private String cefrLevel;

    @Column(name = "total_occurrences", columnDefinition = "int default 0")
    private Integer totalOccurrences = 0;

    @Column(name = "first_encountered_date")
    private LocalDate firstEncounteredDate;

    @Column(name = "last_seen_date")
    private LocalDate lastSeenDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, columnDefinition = "timestamp default CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", columnDefinition = "timestamp default CURRENT_TIMESTAMP on update CURRENT_TIMESTAMP")
    private LocalDateTime updatedAt;

    // Có thể thêm quan hệ với các bảng khác nếu cần
    @OneToMany(mappedBy = "vocabulary", fetch = FetchType.LAZY)
    private List<WordDefinition> definitions = new ArrayList<>();

    @OneToMany(mappedBy = "vocabulary", fetch = FetchType.LAZY)
    private List<LearningProgress> learningProgresses = new ArrayList<>();

    @OneToMany(mappedBy = "vocabulary", fetch = FetchType.LAZY)
    private List<TextAnnotation> textAnnotations = new ArrayList<>();

    @OneToMany(mappedBy = "vocabulary", fetch = FetchType.LAZY)
    private List<ReviewItem> reviewItems = new ArrayList<>();
}

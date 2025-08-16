package com.longtn.vocab.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "review_items",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"review_session_id", "vocabulary_id"}, name = "unique_review_vocabulary")
        },
        indexes = {
                @Index(name = "idx_review_items_session", columnList = "review_session_id"),
                @Index(name = "idx_review_items_vocabulary", columnList = "vocabulary_id"),
                @Index(name = "idx_review_items_correct", columnList = "is_correct")
        }
)
public class ReviewItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_session_id", nullable = false)
    @JsonIgnore
    private ReviewSession reviewSession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vocabulary_id", nullable = false)
    @JsonIgnore
    private Vocabulary vocabulary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "word_definition_id")
    @JsonIgnore
    private WordDefinition wordDefinition;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type")
    private QuestionType questionType;

    @Column(name = "question_text")
    private String questionText;

    @Column(name = "correct_answer", length = 200)
    private String correctAnswer;

    @Column(name = "user_answer", length = 200)
    private String userAnswer;

    @Column(name = "option_a", length = 200)
    private String optionA;

    @Column(name = "option_b", length = 200)
    private String optionB;

    @Column(name = "option_c", length = 200)
    private String optionC;

    @Column(name = "option_d", length = 200)
    private String optionD;

    @Column(name = "is_correct")
    private Boolean isCorrect;

    @Column(name = "response_time_seconds")
    private Integer responseTimeSeconds;

    @Column(name = "difficulty_presented")
    private Integer difficultyPresented;

    @Column(name = "source_context")
    private String sourceContext;

    @CreationTimestamp
    @Column(name = "answered_at", updatable = false)
    private LocalDateTime answeredAt;

    public enum QuestionType {
        WORD_TO_MEANING,
        MEANING_TO_WORD,
        FILL_BLANK,
        PRONUNCIATION
    }
}

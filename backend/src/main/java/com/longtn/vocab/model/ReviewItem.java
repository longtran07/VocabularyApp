package com.longtn.vocab.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "review_items", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"review_session_id", "vocabulary_id"}, name = "unique_review_vocabulary")
})
public class ReviewItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "review_session_id", nullable = false)
    private Long reviewSessionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_session_id", referencedColumnName = "id", insertable = false, updatable = false)
    private ReviewSession reviewSession;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", columnDefinition = "enum('word_to_meaning','meaning_to_word','fill_blank','pronunciation')")
    private QuestionType questionType;

    @Column(name = "question_text", columnDefinition = "text")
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

    @Column(name = "source_context", columnDefinition = "text")
    private String sourceContext;

    @CreationTimestamp
    @Column(name = "answered_at", columnDefinition = "timestamp default CURRENT_TIMESTAMP")
    private LocalDateTime answeredAt;

    public enum QuestionType {
        WORD_TO_MEANING,
        MEANING_TO_WORD,
        FILL_BLANK,
        PRONUNCIATION
    }

    // Có thể thêm quan hệ nếu cần
}
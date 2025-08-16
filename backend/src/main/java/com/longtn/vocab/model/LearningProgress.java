package com.longtn.vocab.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Data
@Entity
@Table(name = "learning_progress",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"user_id", "vocabulary_id"}, name = "unique_user_vocabulary")
        },
        indexes = {
                @Index(name = "idx_learning_progress_user", columnList = "user_id"),
                @Index(name = "idx_learning_progress_mastery", columnList = "mastery_level"),
                @Index(name = "idx_learning_progress_next_review", columnList = "next_review_date"),
                @Index(name = "idx_learning_progress_confidence", columnList = "confidence_score"),
                @Index(name = "idx_learning_progress_priority", columnList = "personal_priority")
        }
)
public class LearningProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vocabulary_id", nullable = false)
    @JsonIgnore
    private Vocabulary vocabulary;

    @Column(name = "first_learned_date", nullable = false)
    private LocalDate firstLearnedDate;

    @Column(name = "last_reviewed_date")
    private LocalDate lastReviewedDate;

    @Column(name = "last_correct_date")
    private LocalDate lastCorrectDate;

    @Column(name = "next_review_date")
    private LocalDate nextReviewDate;

    @Column(name = "total_reviews")
    private Integer totalReviews = 0;

    @Column(name = "correct_answers")
    private Integer correctAnswers = 0;

    @Column(name = "incorrect_answers")
    private Integer incorrectAnswers = 0;

    @Column(name = "consecutive_correct")
    private Integer consecutiveCorrect = 0;

    @Column(name = "max_consecutive_correct")
    private Integer maxConsecutiveCorrect = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "mastery_level")
    private MasteryLevel masteryLevel = MasteryLevel.NEW;

    @Column(name = "confidence_score", precision = 3, scale = 2)
    private BigDecimal confidenceScore = BigDecimal.ZERO;

    @Column(name = "retention_rate", precision = 3, scale = 2)
    private BigDecimal retentionRate;

    @Column(name = "easiness_factor", precision = 4, scale = 2)
    private BigDecimal easinessFactor = new BigDecimal("2.50");

    @Column(name = "interval_days")
    private Integer intervalDays = 1;

    @Column(name = "repetition_number")
    private Integer repetitionNumber = 0;

    @Column(name = "is_favorite")
    private Boolean isFavorite = false;

    @Column(name = "personal_priority")
    private Integer personalPriority = 3;

    @Column(name = "notes")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum MasteryLevel {
        NEW, LEARNING, REVIEWING, MASTERED, FORGOTTEN
    }
}

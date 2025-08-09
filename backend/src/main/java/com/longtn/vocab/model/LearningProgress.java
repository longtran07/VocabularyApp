package com.longtn.vocab.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "learning_progress", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "vocabulary_id"}, name = "unique_user_vocabulary")
})
public class LearningProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vocabulary_id", referencedColumnName = "id", nullable = false)
    private Vocabulary vocabulary;


    @Column(name = "first_learned_date", nullable = false)
    private LocalDate firstLearnedDate;

    @Column(name = "last_reviewed_date")
    private LocalDate lastReviewedDate;

    @Column(name = "last_correct_date")
    private LocalDate lastCorrectDate;

    @Column(name = "next_review_date")
    private LocalDate nextReviewDate;

    @Column(name = "total_reviews", columnDefinition = "int default 0")
    private Integer totalReviews = 0;

    @Column(name = "correct_answers", columnDefinition = "int default 0")
    private Integer correctAnswers = 0;

    @Column(name = "incorrect_answers", columnDefinition = "int default 0")
    private Integer incorrectAnswers = 0;

    @Column(name = "consecutive_correct", columnDefinition = "int default 0")
    private Integer consecutiveCorrect = 0;

    @Column(name = "max_consecutive_correct", columnDefinition = "int default 0")
    private Integer maxConsecutiveCorrect = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "mastery_level", columnDefinition = "enum('new','learning','reviewing','mastered','forgotten') default 'new'")
    private MasteryLevel masteryLevel = MasteryLevel.NEW;

    @Column(name = "confidence_score", columnDefinition = "decimal(3,2) default 0.00")
    private BigDecimal confidenceScore = BigDecimal.ZERO;

    @Column(name = "retention_rate", precision = 3, scale = 2)
    private BigDecimal retentionRate;

    @Column(name = "easiness_factor", columnDefinition = "decimal(4,2) default 2.50")
    private BigDecimal easinessFactor = new BigDecimal("2.50");

    @Column(name = "interval_days", columnDefinition = "int default 1")
    private Integer intervalDays = 1;

    @Column(name = "repetition_number", columnDefinition = "int default 0")
    private Integer repetitionNumber = 0;

    @Column(name = "is_favorite", columnDefinition = "tinyint(1) default 0")
    private Boolean isFavorite = false;

    @Column(name = "personal_priority", columnDefinition = "int default 3")
    private Integer personalPriority = 3;

    @Column(name = "notes", columnDefinition = "text")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, columnDefinition = "timestamp default CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", columnDefinition = "timestamp default CURRENT_TIMESTAMP on update CURRENT_TIMESTAMP")
    private LocalDateTime updatedAt;

    public enum MasteryLevel {
        NEW, LEARNING, REVIEWING, MASTERED, FORGOTTEN
    }
}
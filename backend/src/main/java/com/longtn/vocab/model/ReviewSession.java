package com.longtn.vocab.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "review_sessions")
public class ReviewSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", insertable = false, updatable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_type", columnDefinition = "enum('quick_review','spaced_repetition','quiz','random_test')")
    private SessionType sessionType;

    @Column(name = "total_words", nullable = false)
    private Integer totalWords;

    @Column(name = "completed_words", columnDefinition = "int default 0")
    private Integer completedWords = 0;

    @Column(name = "correct_count", columnDefinition = "int default 0")
    private Integer correctCount = 0;

    @Column(name = "incorrect_count", columnDefinition = "int default 0")
    private Integer incorrectCount = 0;

    @Column(name = "accuracy_percentage", precision = 5, scale = 2)
    private BigDecimal accuracyPercentage;

    @CreationTimestamp
    @Column(name = "started_at", columnDefinition = "timestamp default CURRENT_TIMESTAMP")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "total_duration_seconds")
    private Integer totalDurationSeconds;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", columnDefinition = "enum('in_progress','completed','abandoned') default 'in_progress'")
    private SessionStatus status = SessionStatus.IN_PROGRESS;

    @Column(name = "notes", columnDefinition = "text")
    private String notes;

    @OneToMany(mappedBy = "reviewSession", fetch = FetchType.LAZY)
    private List<ReviewItem> reviewItems = new ArrayList<>();

    public enum SessionType {
        QUICK_REVIEW,
        SPACED_REPETITION,
        QUIZ,
        RANDOM_TEST
    }

    public enum SessionStatus {
        IN_PROGRESS,
        COMPLETED,
        ABANDONED
    }

    // Có thể thêm quan hệ nếu cần
}
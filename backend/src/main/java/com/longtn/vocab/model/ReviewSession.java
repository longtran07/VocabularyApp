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
@Table(name = "review_sessions",
        indexes = {
                @Index(name = "idx_review_sessions_user_date", columnList = "user_id, started_at"),
                @Index(name = "idx_review_sessions_type", columnList = "session_type")
        }
)
public class ReviewSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_type")
    private SessionType sessionType;

    @Column(name = "total_words", nullable = false)
    private Integer totalWords;

    @Column(name = "completed_words")
    private Integer completedWords = 0;

    @Column(name = "correct_count")
    private Integer correctCount = 0;

    @Column(name = "incorrect_count")
    private Integer incorrectCount = 0;

    @Column(name = "accuracy_percentage", precision = 5, scale = 2)
    private BigDecimal accuracyPercentage;

    @CreationTimestamp
    @Column(name = "started_at", updatable = false)
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "total_duration_seconds")
    private Integer totalDurationSeconds;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private SessionStatus status = SessionStatus.IN_PROGRESS;

    @Column(name = "notes")
    private String notes;

    @OneToMany(mappedBy = "reviewSession", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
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
}

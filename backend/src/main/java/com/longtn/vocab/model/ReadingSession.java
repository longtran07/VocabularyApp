package com.longtn.vocab.model;

import com.longtn.vocab.common.SessionStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "reading_sessions",
        indexes = {
                @Index(name = "idx_reading_sessions_title", columnList = "title"),
                @Index(name = "idx_reading_sessions_user_date", columnList = "user_id, session_date")
        }
)
public class ReadingSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)  // ← FIX chính ở đây
    private User user;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private SessionStatus status = SessionStatus.DRAFT;

    @Lob
    @Column(name = "original_text", nullable = false)
    private String originalText;

    @Column(name = "text_source", length = 100)
    private String textSource;

    @Column(name = "text_language", length = 10)
    private String textLanguage = "en";

    @Column(name = "total_word_count")
    private Integer totalWordCount = 0;

    @Column(name = "new_words_count")
    private Integer newWordsCount = 0;

    @Column(name = "estimated_difficulty")
    private Integer estimatedDifficulty = 1;

    @Column(name = "reading_duration_minutes")
    private Integer readingDurationMinutes;

    @Column(name = "session_date")
    private LocalDate sessionDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "notes")
    private String notes;

    @Column(name = "tags", length = 500)
    private String tags;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "final_word_count")
    private Integer finalWordCount;

    @OneToMany(mappedBy = "readingSession", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<TextAnnotation> annotations;

    // Thêm helper method
    public boolean isEditable() {
        return this.status == SessionStatus.DRAFT;
    }
}

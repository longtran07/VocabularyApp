package com.longtn.vocab.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "reading_sessions")
public class ReadingSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", insertable = false, updatable = false)
    private User user;

    @OneToMany(mappedBy = "readingSession", fetch = FetchType.LAZY)
    private List<TextAnnotation> annotations;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Lob
    @Column(name = "original_text", nullable = false, columnDefinition = "LONGTEXT")
    private String originalText;

    @Column(name = "text_source", length = 100)
    private String textSource;

    @Column(name = "text_language", length = 10, columnDefinition = "varchar(10) default 'en'")
    private String textLanguage = "en";

    @Column(name = "total_word_count", columnDefinition = "int default 0")
    private Integer totalWordCount = 0;

    @Column(name = "new_words_count", columnDefinition = "int default 0")
    private Integer newWordsCount = 0;

    @Column(name = "estimated_difficulty", columnDefinition = "int default 1")
    private Integer estimatedDifficulty = 1;

    @Column(name = "reading_duration_minutes")
    private Integer readingDurationMinutes;

    @Column(name = "session_date")
    private LocalDate sessionDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, columnDefinition = "timestamp default CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", columnDefinition = "timestamp default CURRENT_TIMESTAMP on update CURRENT_TIMESTAMP")
    private LocalDateTime updatedAt;

    @Column(name = "notes", columnDefinition = "text")
    private String notes;

    @Column(name = "tags", length = 500)
    private String tags;

    // Nếu có quan hệ với bảng users, có thể thêm reference
}
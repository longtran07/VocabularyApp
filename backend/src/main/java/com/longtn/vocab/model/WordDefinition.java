package com.longtn.vocab.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "word_definitions")
public class WordDefinition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vocabulary_id", nullable = false)
    private Long vocabularyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vocabulary_id", referencedColumnName = "id", insertable = false, updatable = false)
    private Vocabulary vocabulary;

    @Lob
    @Column(name = "definition_vietnamese", nullable = false, columnDefinition = "text")
    private String definitionVietnamese;

    @Lob
    @Column(name = "definition_english", columnDefinition = "text")
    private String definitionEnglish;

    @Column(name = "definition_type", length = 20, columnDefinition = "varchar(20) default 'user'")
    private String definitionType = "user";

    @Column(name = "part_of_speech", length = 30)
    private String partOfSpeech;

    @Lob
    @Column(name = "example_sentence", columnDefinition = "text")
    private String exampleSentence;

    @Lob
    @Column(name = "example_translation", columnDefinition = "text")
    private String exampleTranslation;

    @Column(name = "example_source", length = 100)
    private String exampleSource;

    @Lob
    @Column(name = "usage_note", columnDefinition = "text")
    private String usageNote;

    @Column(name = "synonyms", length = 300)
    private String synonyms;

    @Column(name = "antonyms", length = 300)
    private String antonyms;

    @Column(name = "is_primary", columnDefinition = "tinyint(1) default 0")
    private Boolean isPrimary = false;

    @Column(name = "usage_frequency", columnDefinition = "int default 1")
    private Integer usageFrequency = 1;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, columnDefinition = "timestamp default CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", columnDefinition = "timestamp default CURRENT_TIMESTAMP on update CURRENT_TIMESTAMP")
    private LocalDateTime updatedAt;

    @Column(name = "created_by_user_id")
    private Long createdByUserId;

    // Quan hệ với các bảng khác
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id", referencedColumnName = "id", insertable = false, updatable = false)
    private User createdByUser;

    // Có thể thêm quan hệ nếu cần
    @OneToMany(mappedBy = "wordDefinition")
    private List<TextAnnotation> annotations = new ArrayList<>();
}

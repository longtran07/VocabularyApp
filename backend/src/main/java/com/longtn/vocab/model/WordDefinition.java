package com.longtn.vocab.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Data
@Entity
@Table(name = "word_definitions",
        indexes = {
                @Index(name = "idx_word_definitions_vocab", columnList = "vocabulary_id"),
                @Index(name = "idx_word_definitions_primary", columnList = "is_primary")
        }
)
public class WordDefinition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vocabulary_id", nullable = false)
    @JsonIgnore
    private Vocabulary vocabulary;

    @Column(name = "definition_vietnamese", nullable = false)
    private String definitionVietnamese;

    @Column(name = "definition_english")
    private String definitionEnglish;

    @Column(name = "definition_type", length = 20)
    private String definitionType = "user"; // nguồn nghĩa

    @Column(name = "part_of_speech", length = 30)
    private String partOfSpeech;

    @Column(name = "example_sentence")
    private String exampleSentence; // ví dụ tiếng anh

    @Column(name = "example_translation")
    private String exampleTranslation; // ví dụ tiếng việt

    @Column(name = "example_source", length = 100)
    private String exampleSource;

    @Column(name = "usage_note")
    private String usageNote; // ghi chú cách dùng

    @Column(name = "synonyms", length = 300)
    private String synonyms;

    @Column(name = "antonyms", length = 300)
    private String antonyms;

    @Column(name = "is_primary")
    private Boolean isPrimary = false; // nghĩa chính ?

    @Column(name = "usage_frequency")
    private Integer usageFrequency = 1;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdByUser;

    @OneToMany(mappedBy = "wordDefinition", fetch = FetchType.LAZY)
    private List<TextAnnotation> annotations = new ArrayList<>();
}

package com.longtn.vocab.service;

import com.longtn.vocab.dtos.response.VocabularyPronunciationResponse;
import com.longtn.vocab.dtos.response.VocabularySearchItem;
import com.longtn.vocab.dtos.response.VocabularySearchResponse;
import com.longtn.vocab.exception.VocabularyNotFoundException;
import com.longtn.vocab.model.Vocabulary;
import com.longtn.vocab.model.WordDefinition;
import com.longtn.vocab.repository.VocabularyRepository;
import com.longtn.vocab.repository.WordDefinitionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Log4j2
public class VocabularyServiceImpl implements VocabularyService{
    VocabularyRepository vocabularyRepository;
    WordDefinitionRepository wordDefinitionRepository;

    @Override
    public VocabularySearchResponse searchVocabulary(String query, int limit) {
        log.debug("Searching vocabulary with query: '{}', limit: {}", query, limit);

        String normalizedQuery = query.trim().toLowerCase();

        // Search exact match first, then partial match
        List<Vocabulary> exactMatches = vocabularyRepository.findByWordLowercaseStartingWith(normalizedQuery, PageRequest.of(0, limit));

        boolean exists = !exactMatches.isEmpty() &&
                exactMatches.get(0).getWordLowercase().equals(normalizedQuery);

        List<VocabularySearchItem> searchItems = exactMatches.stream()
                .map(this::mapToSearchItem)
                .collect(Collectors.toList());

        return VocabularySearchResponse.builder()
                .exists(exists)
                .query(query)
                .results(searchItems)
                .totalFound(searchItems.size())
                .build();
    }

    @Override
    public VocabularyPronunciationResponse getPronunciation(Long vocabularyId) {
        log.debug("Getting pronunciation for vocabulary ID: {}", vocabularyId);

        Vocabulary vocabulary = vocabularyRepository.findById(vocabularyId)
                .orElseThrow(() -> new VocabularyNotFoundException("Vocabulary not found with ID: " + vocabularyId));

        boolean ttsAvailable = vocabulary.getPronunciationIpa() != null ||
                vocabulary.getPronunciationSimple() != null;

        return VocabularyPronunciationResponse.builder()
                .vocabularyId(vocabularyId)
                .word(vocabulary.getWord())
                .ipa(vocabulary.getPronunciationIpa())
                .simple(vocabulary.getPronunciationSimple())
                .audioUrl(vocabulary.getAudioUrl())
                .ttsAvailable(ttsAvailable)
                .build();
    }

    private VocabularySearchItem mapToSearchItem(Vocabulary vocabulary) {
        // Get primary definition
        List<WordDefinition> definitions = wordDefinitionRepository.findByVocabularyIdAndIsPrimaryTrue(vocabulary.getId());
        WordDefinition primaryDefinition = definitions.isEmpty() ? null : definitions.get(0);

        // Get all meanings for this word
        List<String> meanings = wordDefinitionRepository.findByVocabularyId(vocabulary.getId())
                .stream()
                .map(WordDefinition::getDefinitionVietnamese)
                .collect(Collectors.toList());

        return VocabularySearchItem.builder()
                .vocabularyId(vocabulary.getId())
                .word(vocabulary.getWord())
                .wordType(vocabulary.getWordType())
                .primaryMeaning(primaryDefinition != null ? primaryDefinition.getDefinitionVietnamese() : null)
                .allMeanings(meanings)
                .pronunciationIpa(vocabulary.getPronunciationIpa())
                .difficultyLevel(vocabulary.getDifficultyLevel())
                .totalOccurrences(vocabulary.getTotalOccurrences())
                .build();
    }
}

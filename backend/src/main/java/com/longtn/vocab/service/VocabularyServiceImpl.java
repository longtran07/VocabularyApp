package com.longtn.vocab.service;

import com.longtn.vocab.common.ConstantResponse;
import com.longtn.vocab.dtos.ApiResponse;
import com.longtn.vocab.dtos.request.AddWordManualRequest;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Log4j2
public class VocabularyServiceImpl implements VocabularyService{
    VocabularyRepository vocabularyRepository;
    WordDefinitionRepository wordDefinitionRepository;

    @Override
    public VocabularySearchResponse searchVocabulary(String query, int page, int size) {
//        String normalizedQuery = query.trim().toLowerCase();
//        Pageable pageable = PageRequest.of(page, size);
//
//        // Search exact match first, then partial match
//        Optional<Vocabulary> exactMatch = vocabularyRepository.findByWordLowercase(normalizedQuery);
//
//        List<Vocabulary> partialMatches = vocabularyRepository.findByWordLowercaseStartingWith(normalizedQuery, pageable);
//        if (exactMatch.isPresent()) {
//            // Loại bỏ exact từ partial nếu có
//            partialMatches = partialMatches.stream()
//                    .filter(v -> !v.getId().equals(exactMatch.get().getId()))
//                    .collect(Collectors.toList());
//        }
//        List<Vocabulary> results = new ArrayList<>();
//        exactMatch.ifPresent(results::add);
//        results.addAll(partialMatches);
//
//        List<VocabularySearchItem> searchItems = results.stream()
//                .map(this::mapToSearchItem)
//                .collect(Collectors.toList());

//        return VocabularySearchResponse.builder()
//                .exists(exactMatch.isPresent())
//                .query(query)
//                .results(searchItems)
//                .totalFound(searchItems.size())
//                .build();
    return null;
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

    @Override
    public ApiResponse<Vocabulary> addVocab(AddWordManualRequest request) {
        Optional<Vocabulary> exitingVocabulary = vocabularyRepository.findByWordLowercase(request.getWord().toLowerCase());
        Vocabulary vocabulary;
        if(exitingVocabulary.isPresent()) {
            return new ApiResponse<>(ConstantResponse.VOCABULARY_EXITING,null);
        }else {
            vocabulary = new Vocabulary();
            vocabulary.setWord(request.getWord());
            vocabulary.setWordLowercase(request.getWord().toLowerCase());
            vocabulary.setPronunciationIpa(request.getIpa());
            vocabulary.setDifficultyLevel(1); // Default
            vocabulary.setCreatedAt(LocalDateTime.now());
            vocabulary = vocabularyRepository.save(vocabulary);

            WordDefinition wordDefinition = new WordDefinition();
            wordDefinition.setVocabulary(vocabulary);
            wordDefinition.setDefinitionVietnamese(request.getVnMeaning());
            wordDefinition.setExampleTranslation(request.getExample());
            wordDefinition.setIsPrimary(true);
            wordDefinition.setUsageNote(request.getNote());
            wordDefinitionRepository.save(wordDefinition);
        }
        return new ApiResponse<>(ConstantResponse.SUCCESS,vocabulary);
    }

    @Override
    public ApiResponse<Page<VocabularySearchItem>> searchVocabularyPage(String query, int page, int size) {
        String normalizedQuery = query.trim().toLowerCase();
        Pageable pageable = PageRequest.of(page, size);

        Optional<Vocabulary> exactMatch = vocabularyRepository.findByWordLowercase(normalizedQuery);
        Page<Vocabulary> partialMatches = vocabularyRepository.findByWordLowercaseStartingWith(normalizedQuery, pageable);

        List<Vocabulary> results = new ArrayList<>();
        exactMatch.ifPresent(results::add);

        // Loại exact khỏi partial
        List<Vocabulary> filteredPartials = partialMatches.getContent().stream()
                .filter(v -> exactMatch.isEmpty() || !v.getId().equals(exactMatch.get().getId()))
                .collect(Collectors.toList());
        results.addAll(filteredPartials);

        List<VocabularySearchItem> items = results.stream()
                .map(this::mapToSearchItem)
                .collect(Collectors.toList());
        Page<VocabularySearchItem> result = new PageImpl<>(items, pageable, partialMatches.getTotalElements());

        return new ApiResponse<>(ConstantResponse.SUCCESS,result);
    }


    private VocabularySearchItem mapToSearchItem(Vocabulary vocabulary) {
        Optional<WordDefinition> primaryDefinition = wordDefinitionRepository
                .findByVocabularyAndIsPrimary(vocabulary, true);

        List<String> meanings = wordDefinitionRepository.findByVocabularyId(vocabulary.getId())
                .stream()
                .map(WordDefinition::getDefinitionVietnamese)
                .collect(Collectors.toList());

        return VocabularySearchItem.builder()
                .vocabularyId(vocabulary.getId())
                .word(vocabulary.getWord())
                .wordType(vocabulary.getWordType())
                .primaryMeaning(primaryDefinition.map(WordDefinition::getDefinitionVietnamese).orElse(null))
                .allMeanings(meanings)
                .pronunciationIpa(vocabulary.getPronunciationIpa())
                .difficultyLevel(vocabulary.getDifficultyLevel())
                .totalOccurrences(vocabulary.getTotalOccurrences())
                .build();
    }
}

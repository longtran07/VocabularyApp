package com.longtn.vocab.service;

import com.longtn.vocab.dtos.response.VocabularyPronunciationResponse;
import com.longtn.vocab.dtos.response.VocabularySearchResponse;

public interface VocabularyService {
    VocabularySearchResponse searchVocabulary(String query, int limit);
    VocabularyPronunciationResponse getPronunciation(Long vocabularyId);
}

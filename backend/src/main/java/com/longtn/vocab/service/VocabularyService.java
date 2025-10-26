package com.longtn.vocab.service;

import com.longtn.vocab.dtos.ApiResponse;
import com.longtn.vocab.dtos.request.AddWordManualRequest;
import com.longtn.vocab.dtos.response.VocabularyInfo;
import com.longtn.vocab.dtos.response.VocabularyPronunciationResponse;
import com.longtn.vocab.dtos.response.VocabularySearchItem;
import com.longtn.vocab.dtos.response.VocabularySearchResponse;
import com.longtn.vocab.model.Vocabulary;
import org.springframework.data.domain.Page;

public interface VocabularyService {
    VocabularySearchResponse searchVocabulary(String query, int page, int size);
    VocabularyPronunciationResponse getPronunciation(Long vocabularyId);
    ApiResponse<Vocabulary> addVocab(AddWordManualRequest request);
    ApiResponse<Page<VocabularySearchItem> >searchVocabularyPage(String query, int page, int size);

}

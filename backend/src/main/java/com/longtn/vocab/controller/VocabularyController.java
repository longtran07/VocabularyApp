package com.longtn.vocab.controller;

import com.longtn.vocab.common.ConstantResponse;
import com.longtn.vocab.dtos.ApiResponse;
import com.longtn.vocab.dtos.request.AddWordManualRequest;
import com.longtn.vocab.dtos.response.VocabularyInfo;
import com.longtn.vocab.dtos.response.VocabularyPronunciationResponse;
import com.longtn.vocab.dtos.response.VocabularySearchItem;
import com.longtn.vocab.dtos.response.VocabularySearchResponse;
import com.longtn.vocab.model.Vocabulary;
import com.longtn.vocab.service.VocabularyService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Log4j2
@RequestMapping("/api/vocabulary")
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)

public class VocabularyController {
    VocabularyService vocabularyService;

    @GetMapping("/search")
    public ApiResponse<Page<VocabularySearchItem>> searchVocabulary(
            @RequestParam (name ="content", defaultValue = "",required = false) String content,
            @RequestParam(name ="page", defaultValue = "0",required = false) int page,
            @RequestParam(name ="size", defaultValue = "10",required = false) int size) {
        return  vocabularyService.searchVocabularyPage(content, page, size);
    }

    @GetMapping("/{id}/pronunciation")
    public ApiResponse<VocabularyPronunciationResponse> getPronunciation(
            @PathVariable Long id) {

        log.info("Getting pronunciation for vocabulary ID: {}", id);

        VocabularyPronunciationResponse response = vocabularyService.getPronunciation(id);
        return new ApiResponse<>(ConstantResponse.SUCCESS, response);
    }

    @PostMapping("")
    public ApiResponse<Vocabulary> addVocab(@RequestBody AddWordManualRequest request){
        return vocabularyService.addVocab(request);
    }
}

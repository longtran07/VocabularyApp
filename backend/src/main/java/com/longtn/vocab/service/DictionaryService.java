package com.longtn.vocab.service;

import com.longtn.vocab.client.ExternalDictionaryClient;
import com.longtn.vocab.dtos.ExternalDefinition;
import com.longtn.vocab.dtos.ExternalDictionaryDTO;
import com.longtn.vocab.dtos.response.DictionaryResponse;
import com.longtn.vocab.model.Vocabulary;
import com.longtn.vocab.model.WordDefinition;
import com.longtn.vocab.repository.TextAnnotationRepository;
import com.longtn.vocab.repository.VocabularyRepository;
import com.longtn.vocab.repository.WordDefinitionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;


import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DictionaryService {

    private final VocabularyRepository vocabRepo;
    private final WordDefinitionRepository defRepo;
    private final ExternalDictionaryClient externalClient;
    private final TextAnnotationRepository textAnnotationRepository;

    private final StorageService storageService;
    private final WebClient webClient;

    public DictionaryResponse lookup(String rawWord) {
        String keyword = rawWord.toLowerCase();

        // 1️⃣ Tìm sẵn trong DB
        Optional<Vocabulary> cached = vocabRepo.findByWordLowercase(keyword);
        if (cached.isPresent() && cached.get().getLastSeenDate() != null &&
                cached.get().getLastSeenDate().isAfter(LocalDate.now().minusDays(30))) {
            return mapToResponse(cached.get());
        }

        // 2️⃣ Gọi external dictionary
        ExternalDictionaryDTO dto = externalClient.fetch(keyword);

        // 3️⃣ Ghi/merge vào DB (upsert)
        Vocabulary vocab = cached.orElseGet(() -> {
            Vocabulary v = new Vocabulary();
            v.setWord(dto.getWord());
            v.setWordLowercase(keyword);
            v.setCreatedAt(LocalDateTime.now());
            return v;
        });
        vocab.setPronunciationIpa(dto.getIpa());
        String cachedAudioUrl = cacheAudioFile(keyword, dto.getAudioUrl());
        vocab.setAudioUrl(cachedAudioUrl);
        vocab.setLastSeenDate(LocalDate.now());
        vocab.setUpdatedAt(LocalDateTime.now());
        vocab = vocabRepo.save(vocab);

        // ✅ Fix: Xử lý definitions với Vietnamese fallback
        for (ExternalDefinition extDef : dto.getDefinitions()) {
            WordDefinition def = new WordDefinition();
            def.setVocabulary(vocab);

            // ✅ Nếu không có tiếng Việt, dùng tiếng Anh làm fallback
            String vietnameseDef = extDef.getMeaningVi();
            if (vietnameseDef == null || vietnameseDef.trim().isEmpty()) {
                vietnameseDef = "[EN] " + extDef.getMeaningEn(); // Prefix để phân biệt
            }
            def.setDefinitionVietnamese(vietnameseDef);

            def.setDefinitionEnglish(extDef.getMeaningEn());
            def.setPartOfSpeech(extDef.getPos());
            def.setExampleSentence(extDef.getExampleEn());
            def.setExampleTranslation(extDef.getExampleVi());
            def.setDefinitionType("dictionary_api");
            def.setIsPrimary(false); // Mặc định không phải primary
            def.setUsageFrequency(1);
            def.setCreatedAt(LocalDateTime.now());
            def.setUpdatedAt(LocalDateTime.now());

            defRepo.save(def);
        }

        return mapToResponse(vocab);
    }

    private DictionaryResponse mapToResponse(Vocabulary vocab) {
        List<WordDefinition> defs = defRepo.findByVocabularyId(vocab.getId());
        List<DictionaryResponse.Definition> list = defs.stream()
                .map(d -> DictionaryResponse.Definition.builder()
                        .meaningVi(d.getDefinitionVietnamese())
                        .partOfSpeech(d.getPartOfSpeech())
                        .examples(List.of(
                                new DictionaryResponse.Example(
                                        d.getExampleSentence(),
                                        d.getExampleTranslation())))
                        .build())
                .toList();

        return DictionaryResponse.builder()
                .word(vocab.getWord())
                .ipa(vocab.getPronunciationIpa())
                .audioUrl(vocab.getAudioUrl())
                .definitions(list)
                .build();
    }

    private String cacheAudioFile(String word, String externalAudioUrl) {
        if (externalAudioUrl == null || externalAudioUrl.isEmpty()) {
            return null;
        }

        try {
            String fileName = word.toLowerCase() + ".mp3";

            // Kiểm tra đã cache chưa
            if (storageService.exists(fileName)) {
                log.debug("Audio file already cached: {}", fileName);
                return storageService.getPublicUrl(fileName);
            }

            // Download audio từ external URL
            log.info("Downloading audio from: {}", externalAudioUrl);
            byte[] audioData = webClient.get()
                    .uri(externalAudioUrl)
                    .retrieve()
                    .bodyToMono(byte[].class)
                    .block(Duration.ofSeconds(10));

            // Lưu vào storage
            storageService.upload(fileName, audioData);

            return storageService.getPublicUrl(fileName);

        } catch (Exception e) {
            log.error("Failed to cache audio for word: {}", word, e);
            return externalAudioUrl; // Fallback to external URL
        }
    }
}


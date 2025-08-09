package com.longtn.vocab.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.longtn.vocab.dtos.ExternalDefinition;
import com.longtn.vocab.dtos.ExternalDictionaryDTO;
import com.longtn.vocab.exception.DictionaryServiceException;
import com.longtn.vocab.exception.WordNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class ExternalDictionaryClient {

    private final WebClient client = WebClient.builder()
            .baseUrl("https://api.dictionaryapi.dev/api/v2/entries/en")
            .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
            .build();

    public ExternalDictionaryDTO fetch(String word) {
        try {
            log.debug("Fetching dictionary data for word: {}", word);

            JsonNode response = client.get()
                    .uri("/{word}", word)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError,
                            clientResponse -> Mono.error(new WordNotFoundException("Word not found: " + word)))
                    .onStatus(HttpStatusCode::is5xxServerError,
                            clientResponse -> Mono.error(new DictionaryServiceException("Dictionary service unavailable")))
                    .bodyToMono(JsonNode.class)
                    .block(Duration.ofSeconds(10));

            return parseResponse(response, word);

        } catch (Exception e) {
            log.error("Error fetching dictionary data for word: {}", word, e);
            throw new DictionaryServiceException("Failed to fetch dictionary data", e);
        }
    }

    private ExternalDictionaryDTO parseResponse(JsonNode response, String word) {
        if (!response.isArray() || response.size() == 0) {
            throw new WordNotFoundException("No definitions found for word: " + word);
        }

        JsonNode firstEntry = response.get(0);

        // Extract word info
        String actualWord = firstEntry.has("word") ? firstEntry.get("word").asText() : word;
        String ipa = extractPronunciation(firstEntry);
        String audioUrl = extractAudioUrl(firstEntry);

        // Extract definitions
        List<ExternalDefinition> definitions = extractDefinitions(firstEntry);

        return ExternalDictionaryDTO.builder()
                .word(actualWord)
                .ipa(ipa)
                .audioUrl(audioUrl)
                .definitions(definitions)
                .build();
    }

    private String extractPronunciation(JsonNode entry) {
        JsonNode phonetics = entry.get("phonetics");
        if (phonetics != null && phonetics.isArray()) {
            for (JsonNode phonetic : phonetics) {
                if (phonetic.has("text")) {
                    return phonetic.get("text").asText();
                }
            }
        }
        return null;
    }

    private String extractAudioUrl(JsonNode entry) {
        JsonNode phonetics = entry.get("phonetics");
        if (phonetics != null && phonetics.isArray()) {
            for (JsonNode phonetic : phonetics) {
                if (phonetic.has("audio") && !phonetic.get("audio").asText().isEmpty()) {
                    return phonetic.get("audio").asText();
                }
            }
        }
        return null;
    }

    private List<ExternalDefinition> extractDefinitions(JsonNode entry) {
        List<ExternalDefinition> definitions = new ArrayList<>();

        JsonNode meanings = entry.get("meanings");
        if (meanings != null && meanings.isArray()) {
            for (JsonNode meaning : meanings) {
                String partOfSpeech = meaning.has("partOfSpeech") ?
                        meaning.get("partOfSpeech").asText() : "unknown";

                JsonNode definitionsArray = meaning.get("definitions");
                if (definitionsArray != null && definitionsArray.isArray()) {
                    for (JsonNode def : definitionsArray) {
                        String englishDefinition = def.has("definition") ?
                                def.get("definition").asText() : "";

                        String example = def.has("example") ?
                                def.get("example").asText() : "";

                        // ✅ Tạm thời dùng nghĩa Anh, có thể thêm translation service sau
                        ExternalDefinition extDef = ExternalDefinition.builder()
                                .meaningEn(englishDefinition)
                                .meaningVi(null) // Sẽ được xử lý trong Service layer
                                .pos(partOfSpeech)
                                .exampleEn(example)
                                .exampleVi(null)
                                .build();

                        definitions.add(extDef);
                    }
                }
            }
        }

        return definitions;
    }

}
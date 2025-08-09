package com.longtn.vocab.controller;



import com.longtn.vocab.dtos.response.DictionaryResponse;
import com.longtn.vocab.service.DictionaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dictionary")
@RequiredArgsConstructor
@Slf4j
public class DictionaryController {

    private final DictionaryService dictionaryService;

    @GetMapping("/{word}")
    public ResponseEntity<DictionaryResponse> lookup(@PathVariable String word) {
        log.info("Looking up word: {}", word);
        DictionaryResponse response = dictionaryService.lookup(word.trim());
        return ResponseEntity.ok(response);
    }
}

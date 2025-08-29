package com.longtn.vocab.service;

import com.longtn.vocab.dtos.ApiResponse;
import com.longtn.vocab.dtos.response.SessionWordsResponseDTO;
import com.longtn.vocab.model.ReadingSession;
import com.longtn.vocab.repository.TextAnnotationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TextReaderServiceImpl implements TextReaderService{
    @Autowired
    private TextAnnotationRepository textAnnotationRepository;


}

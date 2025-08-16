package com.longtn.vocab.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

@Component
@Slf4j
public class StorageService {

    @Value("${app.storage.audio-path:./storage/audio}")
    private String audioPath;

    public void upload(String fileName, byte[] data) throws IOException {
        Path path = Paths.get(audioPath, fileName);
        Files.createDirectories(path.getParent());
        Files.write(path, data, StandardOpenOption.CREATE);
        log.info("Saved audio file: {}", path);
    }

    public boolean exists(String fileName) {
        return Files.exists(Paths.get(audioPath, fileName));
    }

    public String getPublicUrl(String fileName) {
        return "/api/audio/" + fileName; // Sẽ tạo endpoint serve static
    }
}

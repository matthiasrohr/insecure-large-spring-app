package com.example.appsecverificationtarget.web;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class BusinessFileStorage {

    public StoredFile store(String area, Long recordId, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isBlank()) {
            fileName = "upload.bin";
        }
        Path directory = Path.of("runtime", "uploads", area, String.valueOf(recordId));
        Files.createDirectories(directory);
        Path target = directory.resolve(fileName);
        file.transferTo(target);
        return new StoredFile(fileName, file.getContentType(), target.toString());
    }

    public record StoredFile(String fileName, String contentType, String path) {
    }
}

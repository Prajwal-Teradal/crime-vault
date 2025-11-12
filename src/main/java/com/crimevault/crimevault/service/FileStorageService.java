package com.crimevault.crimevault.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class FileStorageService {

    private final Path rootLocation;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    public FileStorageService(
            @Value("${crimevault.upload-dir:uploads}") String uploadDir) throws IOException {
        this.rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(rootLocation);
    }

    public String storeFile(MultipartFile file, String subDirectory) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        Path destinationDir = rootLocation.resolve(subDirectory).normalize();
        Files.createDirectories(destinationDir);

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String extension = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = originalFilename.substring(dotIndex);
        }

        String timestamp = LocalDateTime.now().format(formatter);
        String storedFilename = timestamp + extension;

        Path destinationFile = destinationDir.resolve(storedFilename).normalize();
        Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);

        Path relativePath = rootLocation.relativize(destinationFile);
        return relativePath.toString().replace("\\", "/");
    }

    public void deleteFile(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) {
            return;
        }
        Path filePath = rootLocation.resolve(storedPath).normalize();
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException ignored) {
            // Swallow exception to avoid interrupting main flow; logging can be added later.
        }
    }
}


package com.priyanathbhukta.parallelfilehub.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class StorageService {

    private final Path uploadDirectory;

    public StorageService(@Value("${file.upload-dir}") String uploadDir) {
        this.uploadDirectory = Paths.get(uploadDir);
        try {
            Files.createDirectories(this.uploadDirectory);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    public String storeFile(MultipartFile file) throws IOException {
        String originalFileName = file.getOriginalFilename();
        String storedFileName = UUID.randomUUID().toString() + "_" + originalFileName;
        Path targetLocation = this.uploadDirectory.resolve(storedFileName);

        Files.copy(file.getInputStream(), targetLocation,
                StandardCopyOption.REPLACE_EXISTING);

        return storedFileName;
    }

    public Path getFilePath(String fileName) {
        return this.uploadDirectory.resolve(fileName);
    }
}

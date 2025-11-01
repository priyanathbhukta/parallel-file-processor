package com.priyanathbhukta.parallelfilehub.controller;


import com.priyanathbhukta.parallelfilehub.entity.FileRecord;
import com.priyanathbhukta.parallelfilehub.entity.ProcessingResult;
import com.priyanathbhukta.parallelfilehub.service.FileProcessorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class FileProcessorController {

    private final FileProcessorService fileProcessorService;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadFile(
            @RequestParam("file") MultipartFile file) {

        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Please select a file to upload"));
            }

            FileRecord fileRecord = fileProcessorService.uploadAndProcessFile(file);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "File uploaded successfully");
            response.put("fileId", fileRecord.getId());
            response.put("fileName", fileRecord.getOriginalFileName());
            response.put("status", fileRecord.getStatus());

            return ResponseEntity.ok(response);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to upload file: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<FileRecord>> getAllFiles() {
        List<FileRecord> files = fileProcessorService.getAllFiles();
        return ResponseEntity.ok(files);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FileRecord> getFileById(@PathVariable Long id) {
        try {
            FileRecord fileRecord = fileProcessorService.getFileById(id);
            return ResponseEntity.ok(fileRecord);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/results")
    public ResponseEntity<List<ProcessingResult>> getProcessingResults(
            @PathVariable Long id) {
        List<ProcessingResult> results = fileProcessorService.getProcessingResults(id);
        return ResponseEntity.ok(results);
    }
}

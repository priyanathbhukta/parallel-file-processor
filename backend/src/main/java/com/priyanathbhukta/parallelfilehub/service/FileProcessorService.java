package com.priyanathbhukta.parallelfilehub.service;


import com.priyanathbhukta.parallelfilehub.entity.FileRecord;
import com.priyanathbhukta.parallelfilehub.entity.ProcessingResult;
import com.priyanathbhukta.parallelfilehub.processor.FileProcessorTask;
import com.priyanathbhukta.parallelfilehub.processor.StatusReport;
import com.priyanathbhukta.parallelfilehub.repository.FileRecordRepository;
import com.priyanathbhukta.parallelfilehub.repository.ProcessingResultRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@Slf4j
public class FileProcessorService {

    private final FileRecordRepository fileRecordRepository;
    private final ProcessingResultRepository processingResultRepository;
    private final StorageService storageService;
    private final ExecutorService executorService;

    public FileProcessorService(
            FileRecordRepository fileRecordRepository,
            ProcessingResultRepository processingResultRepository,
            StorageService storageService,
            @Value("${app.thread-pool-size}") int threadPoolSize) {

        this.fileRecordRepository = fileRecordRepository;
        this.processingResultRepository = processingResultRepository;
        this.storageService = storageService;
        this.executorService = Executors.newFixedThreadPool(threadPoolSize);

        log.info("FileProcessorService initialized with thread pool size: {}",
                threadPoolSize);
    }

    public FileRecord uploadAndProcessFile(MultipartFile file) throws IOException {
        // Store file
        String storedFileName = storageService.storeFile(file);
        String filePath = storageService.getFilePath(storedFileName).toString();

        // Create file record
        FileRecord fileRecord = new FileRecord();
        fileRecord.setOriginalFileName(file.getOriginalFilename());
        fileRecord.setStoredFileName(storedFileName);
        fileRecord.setFilePath(filePath);
        fileRecord.setFileSize(file.getSize());
        fileRecord.setStatus(FileRecord.ProcessingStatus.PENDING);
        fileRecord.setUploadedAt(LocalDateTime.now());

        fileRecord = fileRecordRepository.save(fileRecord);

        // Submit for processing
        submitForProcessing(fileRecord);

        return fileRecord;
    }

    private void submitForProcessing(FileRecord fileRecord) {
        fileRecord.setStatus(FileRecord.ProcessingStatus.PROCESSING);
        fileRecordRepository.save(fileRecord);

        StatusReport statusReport = new StatusReport(
                fileRecordRepository,
                processingResultRepository
        );

        FileProcessorTask task = new FileProcessorTask(
                fileRecord.getId(),
                fileRecord.getFilePath(),
                statusReport
        );

        executorService.execute(task);

        log.info("Submitted file for processing: {} (ID: {})",
                fileRecord.getOriginalFileName(), fileRecord.getId());
    }

    public List<FileRecord> getAllFiles() {
        return fileRecordRepository.findAllByOrderByUploadedAtDesc();
    }

    public FileRecord getFileById(Long id) {
        return fileRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found with ID: " + id));
    }

    public List<ProcessingResult> getProcessingResults(Long fileId) {
        return processingResultRepository.findByFileRecordId(fileId);
    }
}

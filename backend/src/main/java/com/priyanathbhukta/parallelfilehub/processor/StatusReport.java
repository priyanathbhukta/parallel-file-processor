package com.priyanathbhukta.parallelfilehub.processor;


import com.priyanathbhukta.parallelfilehub.entity.FileRecord;
import com.priyanathbhukta.parallelfilehub.entity.ProcessingResult;
import com.priyanathbhukta.parallelfilehub.repository.FileRecordRepository;
import com.priyanathbhukta.parallelfilehub.repository.ProcessingResultRepository;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class StatusReport {

    private final AtomicInteger successCount;
    private final AtomicInteger failureCount;
    private final FileRecordRepository fileRecordRepository;
    private final ProcessingResultRepository processingResultRepository;

    public StatusReport(FileRecordRepository fileRecordRepository,
                        ProcessingResultRepository processingResultRepository) {
        this.successCount = new AtomicInteger(0);
        this.failureCount = new AtomicInteger(0);
        this.fileRecordRepository = fileRecordRepository;
        this.processingResultRepository = processingResultRepository;
    }

    public void recordSuccess(Long fileRecordId, Integer recordId,
                              Integer score1, Integer score2) {
        successCount.incrementAndGet();

        // Update file record
        FileRecord fileRecord = fileRecordRepository.findById(fileRecordId)
                .orElseThrow(() -> new RuntimeException("File record not found"));

        // Save processing result
        ProcessingResult result = new ProcessingResult();
        result.setFileRecord(fileRecord);
        result.setRecordId(recordId);
        result.setScore1(score1);
        result.setScore2(score2);
        result.setProcessedAt(LocalDateTime.now());

        processingResultRepository.save(result);

        log.info("Recorded success for file: {} (ID: {})",
                fileRecord.getOriginalFileName(), recordId);
    }

    public void recordFailure(Long fileRecordId, String reason) {
        failureCount.incrementAndGet();

        FileRecord fileRecord = fileRecordRepository.findById(fileRecordId)
                .orElseThrow(() -> new RuntimeException("File record not found"));

        fileRecord.setStatus(FileRecord.ProcessingStatus.FAILED);
        fileRecord.setErrorMessage(reason);
        fileRecord.setProcessedAt(LocalDateTime.now());

        fileRecordRepository.save(fileRecord);

        log.error("Recorded failure for file: {} - {}",
                fileRecord.getOriginalFileName(), reason);
    }

    public void markProcessingComplete(Long fileRecordId, boolean success) {
        FileRecord fileRecord = fileRecordRepository.findById(fileRecordId)
                .orElseThrow(() -> new RuntimeException("File record not found"));

        fileRecord.setStatus(success ?
                FileRecord.ProcessingStatus.SUCCESS :
                FileRecord.ProcessingStatus.FAILED);
        fileRecord.setProcessedAt(LocalDateTime.now());

        fileRecordRepository.save(fileRecord);
    }

    public int getSuccessCount() {
        return successCount.get();
    }

    public int getFailureCount() {
        return failureCount.get();
    }
}

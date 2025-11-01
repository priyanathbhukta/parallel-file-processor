package com.priyanathbhukta.parallelfilehub.processor;


import lombok.extern.slf4j.Slf4j;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

@Slf4j
public class FileProcessorTask implements Runnable {

    private final Long fileRecordId;
    private final String filePath;
    private final StatusReport statusReport;

    public FileProcessorTask(Long fileRecordId, String filePath,
                             StatusReport statusReport) {
        this.fileRecordId = fileRecordId;
        this.filePath = filePath;
        this.statusReport = statusReport;
    }

    @Override
    public void run() {
        log.info("[{}] Starting to process file ID: {}",
                Thread.currentThread().getName(), fileRecordId);

        boolean hasErrors = false;

        try {
            // Read file content
            String content = Files.readString(Paths.get(filePath));

            // Split by lines
            String[] lines = content.split("\n");

            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;

                try {
                    processLine(line);
                } catch (InvalidFileFormatException e) {
                    hasErrors = true;
                    statusReport.recordFailure(fileRecordId,
                            "Invalid format in line: " + line + " - " + e.getMessage());
                }
            }

            // Simulate processing time
            Thread.sleep(500);

            if (!hasErrors) {
                statusReport.markProcessingComplete(fileRecordId, true);
                log.info("[{}] Successfully processed file ID: {}",
                        Thread.currentThread().getName(), fileRecordId);
            } else {
                statusReport.markProcessingComplete(fileRecordId, false);
            }

        } catch (IOException e) {
            statusReport.recordFailure(fileRecordId, "I/O error: " + e.getMessage());
            statusReport.markProcessingComplete(fileRecordId, false);
            log.error("[{}] I/O error processing file ID: {}",
                    Thread.currentThread().getName(), fileRecordId, e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            statusReport.recordFailure(fileRecordId, "Processing interrupted");
            statusReport.markProcessingComplete(fileRecordId, false);
            log.error("[{}] Interrupted while processing file ID: {}",
                    Thread.currentThread().getName(), fileRecordId);
        }
    }

    private void processLine(String line) throws InvalidFileFormatException {
        try {
            String[] parts = line.split(",");

            if (parts.length != 3) {
                throw new InvalidFileFormatException(
                        "Expected 3 comma-separated values, found " + parts.length);
            }

            int recordId = Integer.parseInt(parts[0].trim());
            int score1 = Integer.parseInt(parts[1].trim());
            int score2 = Integer.parseInt(parts[2].trim());

            if (score1 < 0 || score1 > 100 || score2 < 0 || score2 > 100) {
                throw new InvalidFileFormatException(
                        "Scores must be between 0 and 100");
            }

            // Record success
            statusReport.recordSuccess(fileRecordId, recordId, score1, score2);

        } catch (NumberFormatException e) {
            throw new InvalidFileFormatException(
                    "Non-numeric data in numeric field", e);
        }
    }
}

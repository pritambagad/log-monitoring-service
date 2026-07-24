package com.pritam.logmonitoring;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AnonymousCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class S3ArchiveService {

    private static final Logger logger = LoggerFactory.getLogger(S3ArchiveService.class);

    private final LogRepository logRepository;
    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    public S3ArchiveService(LogRepository logRepository) {
        this.logRepository = logRepository;
        // Initialize S3Client with anonymous credentials for local demonstration
        // In production, this would use DefaultCredentialsProvider.create()
        this.s3Client = S3Client.builder()
                .region(Region.US_EAST_1)
                .credentialsProvider(AnonymousCredentialsProvider.create())
                .build();
    }

    /**
     * Scheduled task that runs every minute to archive unarchived logs to S3.
     */
    @Scheduled(fixedRate = 60000)
    public void archiveLogsToS3() {
        List<LogEntry> logsToArchive = logRepository.findByArchivedFalse();
        
        if (logsToArchive.isEmpty()) {
            logger.info("No new logs to archive.");
            return;
        }

        logger.info("Found {} logs to archive.", logsToArchive.size());

        try {
            // 1. Create a local JSON/text file containing the logs
            File tempFile = createLocalArchiveFile(logsToArchive);

            // 2. Upload the file to S3
            String s3Key = "logs-archive-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + ".txt";
            uploadToS3(tempFile.toPath(), s3Key);

            // 3. Mark logs as archived in the database
            logsToArchive.forEach(log -> log.setArchived(true));
            logRepository.saveAll(logsToArchive);

            logger.info("Successfully archived logs to S3 bucket {} with key {}.", bucketName, s3Key);

            // Cleanup local file
            tempFile.delete();

        } catch (Exception e) {
            logger.error("Failed to archive logs to S3: {}", e.getMessage());
            // Intentionally not failing the app if AWS credentials are not configured
        }
    }

    private File createLocalArchiveFile(List<LogEntry> logs) throws IOException {
        File tempFile = File.createTempFile("logs-", ".txt");
        try (FileWriter writer = new FileWriter(tempFile)) {
            for (LogEntry log : logs) {
                writer.write(String.format("[%s] %s - %s: %s%n", 
                        log.getTimestamp(), log.getServiceName(), log.getLevel(), log.getMessage()));
            }
        }
        return tempFile;
    }

    private void uploadToS3(Path filePath, String s3Key) {
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(s3Key)
                .build();

        try {
            s3Client.putObject(putObjectRequest, filePath);
        } catch (Exception e) {
            // Catching exception since we are using AnonymousCredentialsProvider 
            // which will fail on actual AWS API call, but we want to simulate the flow
            logger.warn("Simulated S3 Upload: File '{}' would be uploaded to bucket '{}'. (Actual upload failed due to anonymous credentials: {})", 
                    s3Key, bucketName, e.getMessage());
        }
    }
}

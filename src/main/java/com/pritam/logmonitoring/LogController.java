package com.pritam.logmonitoring;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class LogController {

    private final LogRepository logRepository;

    @Autowired
    public LogController(LogRepository logRepository) {
        this.logRepository = logRepository;
    }

    /**
     * Endpoint to ingest a new log entry.
     */
    @PostMapping
    public ResponseEntity<LogEntry> ingestLog(@RequestBody LogRequest request) {
        LogEntry entry = new LogEntry(
                LocalDateTime.now(),
                request.serviceName(),
                request.level(),
                request.message()
        );
        LogEntry savedEntry = logRepository.save(entry);
        return ResponseEntity.ok(savedEntry);
    }

    /**
     * Endpoint to get all logs.
     */
    @GetMapping
    public ResponseEntity<List<LogEntry>> getAllLogs() {
        return ResponseEntity.ok(logRepository.findAll());
    }

    /**
     * Endpoint to search logs by service name.
     */
    @GetMapping("/search")
    public ResponseEntity<List<LogEntry>> searchLogs(@RequestParam(required = false) String serviceName,
                                                     @RequestParam(required = false) String level) {
        if (serviceName != null) {
            return ResponseEntity.ok(logRepository.findByServiceName(serviceName));
        } else if (level != null) {
            return ResponseEntity.ok(logRepository.findByLevel(level));
        }
        return ResponseEntity.ok(logRepository.findAll());
    }

}

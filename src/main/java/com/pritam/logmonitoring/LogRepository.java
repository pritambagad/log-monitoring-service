package com.pritam.logmonitoring;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LogRepository extends JpaRepository<LogEntry, Long> {
    
    List<LogEntry> findByServiceName(String serviceName);
    
    List<LogEntry> findByLevel(String level);
    
    List<LogEntry> findByArchivedFalse();
}

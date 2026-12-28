package com.smartclinic.service;

import com.smartclinic.document.AuditLog;
import com.smartclinic.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final ObjectProvider<AuditLogRepository> auditLogRepository;

    public AuditService(ObjectProvider<AuditLogRepository> auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void record(Long userId, String userEmail, String action, String details) {
        AuditLogRepository repository = auditLogRepository.getIfAvailable();
        if (repository == null) {
            log.debug("Audit log skipped because MongoDB is not configured");
            return;
        }
        try {
            repository.save(new AuditLog(userId, userEmail, action, details, Instant.now()));
        } catch (RuntimeException ex) {
            log.warn("Audit log was not persisted. MongoDB may be unavailable: {}", ex.getMessage());
        }
    }
}

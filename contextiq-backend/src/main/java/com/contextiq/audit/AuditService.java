package com.contextiq.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final AuditLogRepository repository;

    public AuditService(AuditLogRepository repository) {
        this.repository = repository;
    }

    // never throws: a broken audit log must not break the real action
    public void log(String actorEmail, String action, String targetType,
                    String targetId, String details) {
        try {
            AuditLogEntity e = new AuditLogEntity();
            e.setActorEmail(actorEmail);
            e.setAction(action);
            e.setTargetType(targetType);
            e.setTargetId(targetId);
            if (details != null && details.length() > 500) {
                details = details.substring(0, 500);
            }
            e.setDetails(details);
            repository.save(e);
        } catch (Exception ex) {
            log.warn("Could not write audit log {}: {}", action, ex.getMessage());
        }
    }
}
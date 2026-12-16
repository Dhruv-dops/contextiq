package com.contextiq.audit;

import java.time.Instant;

public record AuditLogResponse(Long id, String actorEmail, String action, String targetType,
                               String targetId, String details, Instant createdAt) {

    public static AuditLogResponse from(AuditLogEntity e) {
        return new AuditLogResponse(e.getId(), e.getActorEmail(), e.getAction(),
                e.getTargetType(), e.getTargetId(), e.getDetails(), e.getCreatedAt());
    }
}
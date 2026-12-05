package com.contextiq.ticket.dto;

import com.contextiq.ticket.TicketEntity;
import com.contextiq.ticket.TicketPriority;
import com.contextiq.ticket.TicketStatus;

import java.time.Instant;

public record TicketResponse(
        Long id,
        String subject,
        String description,
        TicketStatus status,
        TicketPriority priority,
        Instant createdAt,
        Instant updatedAt
) {
    public static TicketResponse from(TicketEntity t) {
        return new TicketResponse(t.getId(), t.getSubject(), t.getDescription(),
                t.getStatus(), t.getPriority(), t.getCreatedAt(), t.getUpdatedAt());
    }
}

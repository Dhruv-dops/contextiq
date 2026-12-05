package com.contextiq.ticket.dto;

import com.contextiq.ticket.TicketEntity;
import com.contextiq.ticket.TicketPriority;
import com.contextiq.ticket.TicketStatus;
import com.contextiq.user.UserEntity;

import java.time.Instant;

public record AgentTicketResponse(
        Long id,
        String subject,
        String description,
        TicketStatus status,
        TicketPriority priority,
        Instant createdAt,
        Instant updatedAt,
        Person customer,
        Person assignedAgent
) {
    public record Person(Long id, String fullName, String email) {
        static Person of(UserEntity u) {
            return u == null ? null : new Person(u.getId(), u.getFullName(), u.getEmail());
        }
    }
    public static AgentTicketResponse from(TicketEntity t) {
        return new AgentTicketResponse(t.getId(), t.getSubject(), t.getDescription(),
                t.getStatus(), t.getPriority(), t.getCreatedAt(), t.getUpdatedAt(),
                Person.of(t.getCustomer()), Person.of(t.getAssignedAgent()));
    }
}

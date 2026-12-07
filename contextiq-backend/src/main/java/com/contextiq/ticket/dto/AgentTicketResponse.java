package com.contextiq.ticket.dto;

import com.contextiq.ticket.TicketEntity;
import com.contextiq.ticket.TicketPriority;
import com.contextiq.ticket.TicketStatus;
import com.contextiq.user.UserEntity;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

public record AgentTicketResponse(
        Long id,
        String subject,
        String description,
        TicketStatus status,
        TicketPriority priority,
        Instant createdAt,
        Instant updatedAt,
        Person customer,
        Person assignedAgent,
        boolean aiAnalyzed,
        String category,
        String summary,
        String sentiment,
        boolean urgent,
        String language,
        List<String> tags
) {
    public record Person(Long id, String fullName, String email) {
        static Person of(UserEntity u) {
            return u == null ? null : new Person(u.getId(), u.getFullName(), u.getEmail());
        }
    }

    public static AgentTicketResponse from(TicketEntity t) {
        List<String> tagList = (t.getTags() == null || t.getTags().isBlank())
                ? List.of()
                : Arrays.stream(t.getTags().split(",")).map(String::trim).toList();

        return new AgentTicketResponse(t.getId(), t.getSubject(), t.getDescription(),
                t.getStatus(), t.getPriority(), t.getCreatedAt(), t.getUpdatedAt(),
                Person.of(t.getCustomer()), Person.of(t.getAssignedAgent()),
                t.isAiAnalyzed(), t.getCategory(), t.getSummary(), t.getSentiment(),
                t.isUrgent(), t.getLanguage(), tagList);
    }
}
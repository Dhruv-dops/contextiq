package com.contextiq.reply;

import java.time.Instant;

public record ReplyResponse(
        Long id, Long ticketId, Long authorId,
        String authorEmail, String authorRole,
        String body, Instant createdAt
) {
    public static ReplyResponse from(ReplyEntity r) {
        return new ReplyResponse(r.getId(), r.getTicket().getId(), r.getAuthor().getId(),
                r.getAuthor().getEmail(), r.getAuthor().getRole().name(),
                r.getBody(), r.getCreatedAt());
    }
}

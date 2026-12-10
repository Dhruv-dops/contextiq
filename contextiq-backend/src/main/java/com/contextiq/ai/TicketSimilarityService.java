package com.contextiq.ai;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketSimilarityService {

    private static final String SCORE_SQL =
            "1 - (t.embedding <=> (SELECT embedding FROM tickets WHERE id = ?))";

    private final JdbcTemplate jdbc;

    public TicketSimilarityService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Other tickets that are still OPEN or IN_PROGRESS and look similar. */
    public List<SimilarTicket> findDuplicates(Long ticketId, int limit, double minScore) {
        return search(ticketId, limit, minScore, "('OPEN', 'IN_PROGRESS')", false);
    }

    /** Resolved or closed tickets that look similar, with their replies. */
    public List<SimilarTicket> findSimilarResolved(Long ticketId, int limit, double minScore) {
        return search(ticketId, limit, minScore, "('RESOLVED', 'CLOSED')", true);
    }

    private List<SimilarTicket> search(Long ticketId, int limit, double minScore,
                                       String statuses, boolean withReplies) {
        int safeLimit = Math.max(1, Math.min(limit, 10));

        String sql = "SELECT t.id, t.subject, t.status, " + SCORE_SQL + " AS score "
                + "FROM tickets t "
                + "WHERE t.id <> ? AND t.embedding IS NOT NULL AND t.status IN " + statuses + " "
                + "ORDER BY score DESC LIMIT ?";

        List<SimilarTicket> found = jdbc.query(sql,
                (rs, i) -> new SimilarTicket(
                        rs.getLong("id"),
                        rs.getString("subject"),
                        rs.getString("status"),
                        rs.getDouble("score"),
                        List.of()),
                ticketId, ticketId, safeLimit);

        return found.stream()
                .filter(t -> t.score() >= minScore)
                .map(t -> withReplies ? withReplies(t) : t)
                .toList();
    }

    private SimilarTicket withReplies(SimilarTicket t) {
        List<String> replies = jdbc.queryForList(
                "SELECT body FROM replies WHERE ticket_id = ? ORDER BY created_at LIMIT 3",
                String.class, t.id());
        return new SimilarTicket(t.id(), t.subject(), t.status(), t.score(), replies);
    }

}
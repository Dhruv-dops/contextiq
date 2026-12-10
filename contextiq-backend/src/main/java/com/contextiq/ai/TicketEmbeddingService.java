package com.contextiq.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class TicketEmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(TicketEmbeddingService.class);
    private static final int BATCH_SIZE = 20;
    private static final int MAX_CHARS = 8000;

    private final JdbcTemplate jdbc;
    private final EmbeddingClient embeddingClient;

    public TicketEmbeddingService(JdbcTemplate jdbc, EmbeddingClient embeddingClient) {
        this.jdbc = jdbc;
        this.embeddingClient = embeddingClient;
    }

    /** Embeds one ticket (used right after a ticket is created). */
    public void indexTicket(Long ticketId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT id, subject, description FROM tickets WHERE id = ?", ticketId);
        if (rows.isEmpty()) {
            return;
        }
        String text = buildText(rows.get(0));
        float[] vector = embeddingClient.embedDocuments(List.of(text)).get(0);
        save(ticketId, vector);
        log.info("Embedded ticket {}", ticketId);
    }

    /** Embeds every ticket that has no embedding yet. Returns how many were done. */
    public int indexAllMissing() {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT id, subject, description FROM tickets WHERE embedding IS NULL ORDER BY id");
        int done = 0;

        for (int start = 0; start < rows.size(); start += BATCH_SIZE) {
            List<Map<String, Object>> batch = rows.subList(start, Math.min(start + BATCH_SIZE, rows.size()));
            List<String> texts = batch.stream().map(this::buildText).toList();

            List<float[]> vectors = embeddingClient.embedDocuments(texts);

            for (int i = 0; i < batch.size(); i++) {
                Long id = ((Number) batch.get(i).get("id")).longValue();
                save(id, vectors.get(i));
                done++;
            }
            log.info("Embedded {} / {} tickets", done, rows.size());
        }
        return done;
    }

    private String buildText(Map<String, Object> row) {
        String subject = (String) row.get("subject");
        String description = (String) row.get("description");
        String text = subject + "\n" + (description == null ? "" : description);
        return text.length() > MAX_CHARS ? text.substring(0, MAX_CHARS) : text;
    }

    private void save(Long ticketId, float[] vector) {
        jdbc.update("UPDATE tickets SET embedding = CAST(? AS vector) WHERE id = ?",
                EmbeddingClient.toVectorLiteral(vector), ticketId);
    }

}
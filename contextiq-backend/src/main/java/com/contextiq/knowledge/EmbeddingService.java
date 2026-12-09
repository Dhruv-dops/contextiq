package com.contextiq.knowledge;


import com.contextiq.ai.EmbeddingClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);
    private static final int BATCH_SIZE = 20;

    private final JdbcTemplate jdbc;
    private final EmbeddingClient embeddingClient;

    public EmbeddingService(JdbcTemplate jdbc, EmbeddingClient embeddingClient) {
        this.jdbc = jdbc;
        this.embeddingClient = embeddingClient;
    }

    /** Embeds every chunk that has no embedding yet. Returns how many were done. */
    public int indexAllMissing() {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT id, content FROM knowledge_chunks WHERE embedding IS NULL ORDER BY id");
        int done = 0;

        for (int start = 0; start < rows.size(); start += BATCH_SIZE) {
            List<Map<String, Object>> batch = rows.subList(start, Math.min(start + BATCH_SIZE, rows.size()));
            List<String> texts = batch.stream().map(r -> (String) r.get("content")).toList();

            List<float[]> vectors = embeddingClient.embedDocuments(texts);

            for (int i = 0; i < batch.size(); i++) {
                Long id = ((Number) batch.get(i).get("id")).longValue();
                jdbc.update("UPDATE knowledge_chunks SET embedding = CAST(? AS vector) WHERE id = ?",
                        EmbeddingClient.toVectorLiteral(vectors.get(i)), id);
                done++;
            }
            log.info("Embedded {} / {} chunks", done, rows.size());
        }
        return done;
    }

}

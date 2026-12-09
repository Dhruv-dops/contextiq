package com.contextiq.knowledge;

import com.contextiq.ai.EmbeddingClient;
import com.contextiq.knowledge.dto.KnowledgeSearchResult;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgeSearchService {

    private final JdbcTemplate jdbc;
    private final EmbeddingClient embeddingClient;

    public KnowledgeSearchService(JdbcTemplate jdbc, EmbeddingClient embeddingClient) {
        this.jdbc = jdbc;
        this.embeddingClient = embeddingClient;
    }

    public List<KnowledgeSearchResult> search(String query, int limit) {
        String vector = EmbeddingClient.toVectorLiteral(embeddingClient.embedQuery(query));

        // <=> is cosine distance. score = 1 - distance (higher = more similar)
        return jdbc.query("""
                SELECT c.id, c.document_id, d.title, c.chunk_index, c.content,
                       1 - (c.embedding <=> CAST(? AS vector)) AS score
                FROM knowledge_chunks c
                JOIN knowledge_documents d ON d.id = c.document_id
                WHERE c.embedding IS NOT NULL
                ORDER BY c.embedding <=> CAST(? AS vector)
                LIMIT ?
                """,
                (rs, i) -> new KnowledgeSearchResult(
                        rs.getLong("id"),
                        rs.getLong("document_id"),
                        rs.getString("title"),
                        rs.getInt("chunk_index"),
                        rs.getString("content"),
                        rs.getDouble("score")),
                vector, vector, limit);
    }

}

ALTER TABLE tickets ADD COLUMN embedding vector(768);

CREATE INDEX idx_tickets_embedding
    ON tickets USING hnsw (embedding vector_cosine_ops);
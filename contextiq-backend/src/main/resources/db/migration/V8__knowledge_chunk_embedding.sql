ALTER TABLE knowledge_chunks ADD COLUMN embedding vector(768);

CREATE INDEX idx_knowledge_chunks_embedding
    ON knowledge_chunks USING hnsw (embedding vector_cosine_ops);
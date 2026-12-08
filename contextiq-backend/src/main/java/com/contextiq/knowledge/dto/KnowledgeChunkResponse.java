package com.contextiq.knowledge.dto;

import com.contextiq.knowledge.KnowledgeChunkEntity;

public record KnowledgeChunkResponse(Long id, int chunkIndex, String content) {
    public static KnowledgeChunkResponse from(KnowledgeChunkEntity c) {
        return new KnowledgeChunkResponse(c.getId(), c.getChunkIndex(), c.getContent());
    }
}

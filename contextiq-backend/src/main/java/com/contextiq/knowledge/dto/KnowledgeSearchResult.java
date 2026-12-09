package com.contextiq.knowledge.dto;

public record KnowledgeSearchResult(
        Long chunkId,
        Long documentId,
        String documentTitle,
        int chunkIndex,
        String content,
        double score
) {
}

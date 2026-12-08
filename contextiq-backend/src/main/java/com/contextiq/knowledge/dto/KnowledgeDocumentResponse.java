package com.contextiq.knowledge.dto;

import com.contextiq.knowledge.KnowledgeDocumentEntity;

import java.time.Instant;

public record KnowledgeDocumentResponse(
        Long id,
        String title,
        String fileName,
        String contentType,
        int charCount,
        int chunkCount,
        String uploadedByEmail,
        Instant createdAt
) {
    public static KnowledgeDocumentResponse from(KnowledgeDocumentEntity d) {
        return new KnowledgeDocumentResponse(d.getId(), d.getTitle(), d.getFileName(),
                d.getContentType(), d.getCharCount(), d.getChunkCount(),
                d.getUploadedBy().getEmail(), d.getCreatedAt());
    }
}

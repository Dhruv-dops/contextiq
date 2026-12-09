package com.contextiq.knowledge;

import com.contextiq.knowledge.dto.KnowledgeUploadedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class KnowledgeUploadedListener {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeUploadedListener.class);

    private final EmbeddingService embeddingService;

    public KnowledgeUploadedListener(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onUploaded(KnowledgeUploadedEvent event) {
        try {
            int done = embeddingService.indexAllMissing();
            log.info("Auto-embedded {} chunks after upload of document {}", done, event.documentId());
        } catch (Exception ex) {
            log.warn("Auto-embedding failed for document {}. Use /reindex later.", event.documentId(), ex);
        }
    }

}

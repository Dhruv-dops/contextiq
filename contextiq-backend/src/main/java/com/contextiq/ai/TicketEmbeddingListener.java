package com.contextiq.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class TicketEmbeddingListener {

    private static final Logger log = LoggerFactory.getLogger(TicketEmbeddingListener.class);

    private final TicketEmbeddingService service;

    public TicketEmbeddingListener(TicketEmbeddingService service) {
        this.service = service;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTicketCreated(TicketCreatedEvent event) {
        try {
            service.indexTicket(event.ticketId());
        } catch (Exception e) {
            log.warn("Could not embed ticket {}. Use /api/admin/tickets/reindex later. Reason: {}",
                    event.ticketId(), e.getMessage());
        }
    }

}
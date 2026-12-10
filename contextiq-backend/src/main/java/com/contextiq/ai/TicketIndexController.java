package com.contextiq.ai;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/tickets")
public class TicketIndexController {

    private final TicketEmbeddingService service;

    public TicketIndexController(TicketEmbeddingService service) {
        this.service = service;
    }

    @PostMapping("/reindex")
    public Map<String, Integer> reindex() {
        return Map.of("indexed", service.indexAllMissing());
    }

}
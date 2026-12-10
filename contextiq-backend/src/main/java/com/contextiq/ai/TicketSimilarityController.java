package com.contextiq.ai;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/agent/tickets")
public class TicketSimilarityController {

    private final TicketSimilarityService service;

    public TicketSimilarityController(TicketSimilarityService service) {
        this.service = service;
    }

    @GetMapping("/{id}/duplicates")
    public List<SimilarTicket> duplicates(@PathVariable Long id,
                                          @RequestParam(defaultValue = "3") int limit,
                                          @RequestParam(defaultValue = "0.75") double minScore) {
        return service.findDuplicates(id, limit, minScore);
    }

    @GetMapping("/{id}/similar-resolved")
    public List<SimilarTicket> similarResolved(@PathVariable Long id,
                                               @RequestParam(defaultValue = "3") int limit,
                                               @RequestParam(defaultValue = "0.65") double minScore) {
        return service.findSimilarResolved(id, limit, minScore);
    }

}
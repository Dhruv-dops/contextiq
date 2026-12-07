package com.contextiq.ai;

import com.contextiq.ticket.TicketRepository;
import com.contextiq.ticket.TicketStatus;
import com.contextiq.ticket.dto.AgentTicketResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/agent")
public class AgentAiController {

    private final TicketAnalysisService analysisService;

    private final TicketRepository ticketRepository;


    public AgentAiController(TicketAnalysisService analysisService, TicketRepository ticketRepository) {
        this.analysisService = analysisService;
        this.ticketRepository = ticketRepository;
    }

    @PostMapping("/tickets/{id}/analyze")
    public AgentTicketResponse analyze(@PathVariable Long id) {
        AgentTicketResponse current = analysisService.getAgentView(id);
        if (current.aiAnalyzed()) {
            return current;
        }
        analysisService.analyze(id);
        AgentTicketResponse result = analysisService.getAgentView(id);
        if (!result.aiAnalyzed()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "AI is busy. Try again.");
        }
        return result;
    }

    @GetMapping("/ticket-counts")
    public Map<String, Long> counts() {
        Map<String, Long> result = new LinkedHashMap<>();
        long total = 0;
        for (TicketStatus s : TicketStatus.values()) {
            long count = ticketRepository.countByStatus(s);
            result.put(s.name(), count);
            total += count;
        }
        result.put("ALL", total);
        return result;
    }

}

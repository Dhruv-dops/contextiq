package com.contextiq.ai;

import com.contextiq.ticket.TicketStatsService;
import com.contextiq.ticket.dto.AgentTicketResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/agent")
public class AgentAiController {

    private final TicketAnalysisService analysisService;
    private final TicketStatsService statsService;

    public AgentAiController(TicketAnalysisService analysisService, TicketStatsService statsService) {
        this.analysisService = analysisService;
        this.statsService = statsService;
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
        return statsService.counts();
    }
}
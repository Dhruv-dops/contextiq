package com.contextiq.ai;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/agent/assistant")
public class AgentAssistantController {

    public record AssistantRequest(String message, Long ticketId) {
    }

    private final AgentAssistantService service;

    public AgentAssistantController(AgentAssistantService service) {
        this.service = service;
    }

    @PostMapping
    public AgentAssistantService.AssistantResponse ask(@RequestBody AssistantRequest request) {
        if (request.message() == null || request.message().isBlank()
                || request.message().length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Message is required (max 1000 characters)");
        }
        return service.ask(request.message(), request.ticketId());
    }

}
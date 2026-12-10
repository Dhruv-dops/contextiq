package com.contextiq.ai;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent/tickets")
public class AgentSuggestController {

    private final ReplySuggestionService service;

    public AgentSuggestController(ReplySuggestionService service) {
        this.service = service;
    }

    @PostMapping("/{id}/suggest-reply")
    public SuggestedReply suggest(@PathVariable Long id) {
        return service.suggest(id);
    }

}
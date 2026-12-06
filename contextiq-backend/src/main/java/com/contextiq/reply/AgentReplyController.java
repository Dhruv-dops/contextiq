package com.contextiq.reply;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agent/tickets/{ticketId}/replies")
public class AgentReplyController {

    private final ReplyService service;

    public AgentReplyController(ReplyService service) {
        this.service = service;
    }

    @GetMapping
    public List<ReplyResponse> list(@PathVariable Long ticketId) {
        return service.listForAgent(ticketId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReplyResponse add(@PathVariable Long ticketId,
                             @Valid @RequestBody CreateReplyRequest request,
                             Authentication auth) {
        return service.addForAgent(ticketId, auth.getName(), request.body());
    }
}

package com.contextiq.reply;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets/{ticketId}/replies")
public class ReplyController {

    private final ReplyService service;

    public ReplyController(ReplyService service) {
        this.service = service;
    }

    @GetMapping
    public List<ReplyResponse> list(@PathVariable Long ticketId, Authentication auth) {
        return service.listForCustomer(ticketId, auth.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReplyResponse add(@PathVariable Long ticketId,
                             @Valid @RequestBody CreateReplyRequest request,
                             Authentication auth) {
        return service.addForCustomer(ticketId, auth.getName(), request.body());
    }
}

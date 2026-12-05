package com.contextiq.ticket;

import com.contextiq.common.PageResponse;
import com.contextiq.ticket.dto.AgentTicketResponse;
import com.contextiq.ticket.dto.UpdateStatusRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent/tickets")
public class AgentTicketController {

    private final AgentTicketService service;

    public AgentTicketController(AgentTicketService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<AgentTicketResponse> inbox(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) AssignedFilter assigned,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        return service.inbox(authentication.getName(), status, priority, assigned, q, page, size);
    }

    @GetMapping("/{id}")
    public AgentTicketResponse getOne(@PathVariable Long id) {
        return service.getOne(id);
    }

    @PostMapping("/{id}/assign-to-me")
    public AgentTicketResponse assignToMe(@PathVariable Long id, Authentication authentication) {
        return service.assignToMe(authentication.getName(), id);
    }

    @PatchMapping("/{id}/status")
    public AgentTicketResponse updateStatus(@PathVariable Long id,
                                            @Valid @RequestBody UpdateStatusRequest request,
                                            Authentication authentication) {
        return service.updateStatus(authentication.getName(), id, request.status());
    }

}

package com.contextiq.ticket;

import com.contextiq.ticket.dto.CreateTicketRequest;
import com.contextiq.ticket.dto.TicketResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse create(@Valid @RequestBody CreateTicketRequest request,
                                 Authentication authentication) {
        return ticketService.create(authentication.getName(), request);
    }

    @GetMapping
    public List<TicketResponse> myTickets(Authentication authentication) {
        return ticketService.myTickets(authentication.getName());
    }

    @GetMapping("/{id}")
    public TicketResponse getOne(@PathVariable Long id, Authentication authentication) {
        return ticketService.getMyTicket(authentication.getName(), id);
    }

}

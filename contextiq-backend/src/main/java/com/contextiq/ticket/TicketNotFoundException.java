package com.contextiq.ticket;

public class TicketNotFoundException extends RuntimeException{

    public TicketNotFoundException(Long id) {
        super("Ticket not found: " + id);
    }

}

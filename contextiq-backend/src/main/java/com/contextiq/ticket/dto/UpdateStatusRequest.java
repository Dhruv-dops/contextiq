package com.contextiq.ticket.dto;

import com.contextiq.ticket.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
        @NotNull(message = "Status is required") TicketStatus status
) {}

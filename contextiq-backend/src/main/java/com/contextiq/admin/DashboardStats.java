package com.contextiq.admin;

import java.io.Serializable;
import java.time.Instant;
import java.util.Map;

public record DashboardStats(Map<String, Long> ticketsByStatus,
                             Map<String, Long> usersByRole,
                             long urgentTickets,
                             long aiAnalyzedTickets,
                             long unassignedOpenTickets,
                             long auditEventsLast24h,
                             Instant generatedAt) implements Serializable {
}
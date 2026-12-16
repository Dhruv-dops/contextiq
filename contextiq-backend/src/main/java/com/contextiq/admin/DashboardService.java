package com.contextiq.admin;

import com.contextiq.audit.AuditLogRepository;
import com.contextiq.ticket.TicketRepository;
import com.contextiq.ticket.TicketStatsService;
import com.contextiq.ticket.TicketStatus;
import com.contextiq.user.Role;
import com.contextiq.user.UserRepo;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class DashboardService {

    private final TicketRepository ticketRepository;
    private final TicketStatsService ticketStats;
    private final UserRepo userRepo;
    private final AuditLogRepository auditRepo;

    public DashboardService(TicketRepository ticketRepository, TicketStatsService ticketStats,
                            UserRepo userRepo, AuditLogRepository auditRepo) {
        this.ticketRepository = ticketRepository;
        this.ticketStats = ticketStats;
        this.userRepo = userRepo;
        this.auditRepo = auditRepo;
    }

    @Cacheable(value = "dashboardStats", key = "'all'")
    public DashboardStats stats() {
        Map<String, Long> users = new LinkedHashMap<>();
        for (Role r : Role.values()) {
            users.put(r.name(), userRepo.countByRole(r));
        }
        return new DashboardStats(
                ticketStats.counts(),
                users,
                ticketRepository.countByUrgentTrue(),
                ticketRepository.countByAiAnalyzedTrue(),
                ticketRepository.countByStatusAndAssignedAgentIsNull(TicketStatus.OPEN),
                auditRepo.countByCreatedAtAfter(Instant.now().minus(24, ChronoUnit.HOURS)),
                Instant.now());
    }
}
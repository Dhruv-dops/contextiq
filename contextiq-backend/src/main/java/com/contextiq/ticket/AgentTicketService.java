package com.contextiq.ticket;

import com.contextiq.audit.AuditService;
import com.contextiq.common.PageResponse;
import com.contextiq.ticket.dto.AgentTicketResponse;
import com.contextiq.user.Role;
import com.contextiq.user.UserEntity;
import com.contextiq.user.UserRepo;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class AgentTicketService {

    private final TicketRepository ticketRepository;
    private final UserRepo userRepo;
    private final AuditService audit;

    public AgentTicketService(TicketRepository ticketRepository, UserRepo userRepo,
                              AuditService audit) {
        this.ticketRepository = ticketRepository;
        this.userRepo = userRepo;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public PageResponse<AgentTicketResponse> inbox(String email, TicketStatus status,
                                                   TicketPriority priority, AssignedFilter assigned,
                                                   String q, int page, int size) {
        UserEntity me = findUser(email);

        Specification<TicketEntity> spec = (root, query, cb) -> cb.conjunction();

        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (priority != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("priority"), priority));
        }
        if (assigned == AssignedFilter.ME) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("assignedAgent").get("id"), me.getId()));
        } else if (assigned == AssignedFilter.UNASSIGNED) {
            spec = spec.and((root, query, cb) -> cb.isNull(root.get("assignedAgent")));
        }
        if (q != null && !q.isBlank()) {
            String like = "%" + q.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("subject")), like));
        }

        // page starts at 0, size is limited to 1..50, newest first
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt"));

        return PageResponse.from(ticketRepository.findAll(spec, pageable)
                .map(AgentTicketResponse::from));
    }

    @Transactional(readOnly = true)
    public AgentTicketResponse getOne(Long id) {
        return AgentTicketResponse.from(findTicket(id));
    }

    @Transactional
    @CacheEvict(value = {"ticketCounts", "dashboardStats"}, allEntries = true)
    public AgentTicketResponse assignToMe(String email, Long id) {
        UserEntity me = findUser(email);
        TicketEntity ticket = findTicket(id);

        UserEntity current = ticket.getAssignedAgent();
        if (current != null && !current.getId().equals(me.getId())) {
            throw new TicketConflictException("Ticket is already assigned to another agent");
        }

        ticket.setAssignedAgent(me);
        if (ticket.getStatus() == TicketStatus.OPEN) {
            ticket.setStatus(TicketStatus.IN_PROGRESS);
        }
        AgentTicketResponse response = AgentTicketResponse.from(ticketRepository.save(ticket));
        audit.log(email, "TICKET_ASSIGNED", "TICKET", String.valueOf(id), "Assigned to " + email);
        return response;
    }

    @Transactional
    @CacheEvict(value = {"ticketCounts", "dashboardStats"}, allEntries = true)
    public AgentTicketResponse updateStatus(String email, Long id, TicketStatus newStatus) {
        UserEntity me = findUser(email);
        TicketEntity ticket = findTicket(id);

        boolean isAdmin = me.getRole() == Role.ADMIN;
        boolean isAssignee = ticket.getAssignedAgent() != null
                && ticket.getAssignedAgent().getId().equals(me.getId());

        if (!isAdmin && !isAssignee) {
            throw new AccessDeniedException("Only the assigned agent can change the status");
        }

        TicketStatus old = ticket.getStatus();
        ticket.setStatus(newStatus);
        AgentTicketResponse response = AgentTicketResponse.from(ticketRepository.save(ticket));
        audit.log(email, "TICKET_STATUS_CHANGED", "TICKET", String.valueOf(id),
                old + " -> " + newStatus);
        return response;
    }

    private TicketEntity findTicket(Long id) {
        return ticketRepository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
    }

    private UserEntity findUser(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found"));
    }

}
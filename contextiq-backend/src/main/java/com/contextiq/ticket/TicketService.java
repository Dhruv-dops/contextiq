package com.contextiq.ticket;

import com.contextiq.ticket.dto.CreateTicketRequest;
import com.contextiq.ticket.dto.TicketResponse;
import com.contextiq.user.UserEntity;
import com.contextiq.user.UserRepo;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final UserRepo userRepo;

    public TicketService(TicketRepository ticketRepository, ApplicationEventPublisher eventPublisher, UserRepo userRepo) {
        this.ticketRepository = ticketRepository;
        this.eventPublisher = eventPublisher;
        this.userRepo = userRepo;
    }

    @Transactional
    public TicketResponse create(String email, CreateTicketRequest request) {
        UserEntity customer = findUser(email);

        TicketEntity ticket = new TicketEntity();
        ticket.setSubject(request.subject().trim());
        ticket.setDescription(request.description().trim());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setPriority(TicketPriority.MEDIUM);
        ticket.setCustomer(customer);

        TicketEntity saved = ticketRepository.save(ticket);
        eventPublisher.publishEvent(new com.contextiq.ai.TicketCreatedEvent(saved.getId()));

        return TicketResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> myTickets(String email) {
        UserEntity customer = findUser(email);
        return ticketRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream()
                .map(TicketResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TicketResponse getMyTicket(String email, Long ticketId) {
        UserEntity customer = findUser(email);
        return ticketRepository.findByIdAndCustomerId(ticketId, customer.getId())
                .map(TicketResponse::from)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));
    }

    private UserEntity findUser(String email) {
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found"));
    }

}

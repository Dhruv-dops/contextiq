package com.contextiq.reply;

import com.contextiq.ticket.*;
import com.contextiq.user.UserEntity;
import com.contextiq.user.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReplyService {

    private final ReplyRepository replyRepository;
    private final TicketRepository ticketRepository;
    private final UserRepo userRepo;

    public ReplyService(ReplyRepository replyRepository,
                        TicketRepository ticketRepository,
                        UserRepo userRepo) {
        this.replyRepository = replyRepository;
        this.ticketRepository = ticketRepository;
        this.userRepo = userRepo;
    }

    // ---------- customer ----------
    @Transactional(readOnly = true)
    public List<ReplyResponse> listForCustomer(Long ticketId, String email) {
        UserEntity user = findUser(email);
        TicketEntity ticket = findOwnTicket(ticketId, user);
        return list(ticket.getId());
    }

    @Transactional
    public ReplyResponse addForCustomer(Long ticketId, String email, String body) {
        UserEntity user = findUser(email);
        TicketEntity ticket = findOwnTicket(ticketId, user);
        return save(ticket, user, body);
    }

    // ---------- agent / admin ----------
    @Transactional(readOnly = true)
    public List<ReplyResponse> listForAgent(Long ticketId) {
        TicketEntity ticket = findAnyTicket(ticketId);
        return list(ticket.getId());
    }

    @Transactional
    public ReplyResponse addForAgent(Long ticketId, String email, String body) {
        UserEntity user = findUser(email);
        TicketEntity ticket = findAnyTicket(ticketId);
        return save(ticket, user, body);
    }

    // ---------- helpers ----------
    private UserEntity findUser(String email) {
        return userRepo.findByEmail(email).orElseThrow();
    }

    private TicketEntity findAnyTicket(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException(id));
    }

    private TicketEntity findOwnTicket(Long id, UserEntity user) {
        TicketEntity ticket = findAnyTicket(id);
        if (!ticket.getCustomer().getId().equals(user.getId())) {
            throw new TicketNotFoundException(id); // not yours = 404
        }
        return ticket;
    }

    private List<ReplyResponse> list(Long ticketId) {
        return replyRepository.findByTicketIdOrderByCreatedAtAsc(ticketId)
                .stream().map(ReplyResponse::from).toList();
    }

    private ReplyResponse save(TicketEntity ticket, UserEntity author, String body) {
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new TicketConflictException("Ticket is closed. No new replies allowed.");
        }
        ReplyEntity reply = new ReplyEntity();
        reply.setTicket(ticket);
        reply.setAuthor(author);   // author comes from the session
        reply.setBody(body.trim());
        return ReplyResponse.from(replyRepository.save(reply));
    }

}

package com.contextiq.reply;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReplyRepository extends JpaRepository<ReplyEntity, Long> {
    List<ReplyEntity> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
}

package com.contextiq.ticket;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<TicketEntity,Long> , JpaSpecificationExecutor<TicketEntity> {

    List<TicketEntity> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    long countByStatus(TicketStatus status);

    long countByUrgentTrue();

    long countByAiAnalyzedTrue();

    long countByStatusAndAssignedAgentIsNull(TicketStatus status);

    Optional<TicketEntity> findByIdAndCustomerId(Long id, Long customerId);

    // loads customer and agent in the same query (faster inbox)
    @Override
    @EntityGraph(attributePaths = {"customer", "assignedAgent"})
    Page<TicketEntity> findAll(Specification<TicketEntity> spec, Pageable pageable);
}
package com.ticketportal.backend.repository;

import com.ticketportal.backend.entity.Ticket;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findAllByOrderByUpdatedAtDesc();

    List<Ticket> findByUserIdOrderByUpdatedAtDesc(Long userId);

    List<Ticket> findByAssignedAgentIdOrderByUpdatedAtDesc(Long assignedAgentId);

    long countByAssignedAgentIdAndStatusNameNot(Long assignedAgentId, String statusName);

    List<Ticket> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrderByUpdatedAtDesc(
            String title, String description, String category);
}

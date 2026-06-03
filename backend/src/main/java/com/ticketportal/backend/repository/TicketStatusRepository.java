package com.ticketportal.backend.repository;

import com.ticketportal.backend.entity.TicketStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketStatusRepository extends JpaRepository<TicketStatus, Long> {
    Optional<TicketStatus> findByName(String name);
}

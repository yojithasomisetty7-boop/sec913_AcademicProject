package com.ticketportal.backend.service;

import com.ticketportal.backend.dto.TicketDtos.CreateTicketRequest;
import com.ticketportal.backend.dto.TicketDtos.TicketHistoryResponse;
import com.ticketportal.backend.dto.TicketDtos.TicketResponse;
import com.ticketportal.backend.dto.TicketDtos.TicketStatusResponse;
import com.ticketportal.backend.dto.TicketDtos.UpdateTicketRequest;
import com.ticketportal.backend.entity.AppUser;
import com.ticketportal.backend.entity.Ticket;
import com.ticketportal.backend.entity.TicketHistory;
import com.ticketportal.backend.entity.TicketStatus;
import com.ticketportal.backend.exception.ResourceNotFoundException;
import com.ticketportal.backend.repository.AppUserRepository;
import com.ticketportal.backend.repository.TicketHistoryRepository;
import com.ticketportal.backend.repository.TicketRepository;
import com.ticketportal.backend.repository.TicketStatusRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class TicketService {
    private final TicketRepository ticketRepository;
    private final TicketStatusRepository statusRepository;
    private final AppUserRepository userRepository;
    private final TicketHistoryRepository historyRepository;

    public TicketService(
            TicketRepository ticketRepository,
            TicketStatusRepository statusRepository,
            AppUserRepository userRepository,
            TicketHistoryRepository historyRepository) {
        this.ticketRepository = ticketRepository;
        this.statusRepository = statusRepository;
        this.userRepository = userRepository;
        this.historyRepository = historyRepository;
    }

    @Transactional
    public TicketResponse create(CreateTicketRequest request) {
        AppUser user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        TicketStatus status = statusRepository.findByName("OPEN")
                .orElseThrow(() -> new ResourceNotFoundException("Default status not found"));
        AppUser assignedAgent = selectLeastLoadedAgent();

        Ticket ticket = new Ticket();
        ticket.setUser(user);
        ticket.setAssignedAgent(assignedAgent);
        ticket.setStatus(status);
        ticket.setTitle(request.title().trim());
        ticket.setCategory(request.category().trim());
        ticket.setDescription(request.description().trim());
        ticket.setPriority(normalizePriority(request.priority()));
        Ticket saved = ticketRepository.save(ticket);
        historyRepository.save(new TicketHistory(saved, "status", null, status.getName()));
        historyRepository.save(new TicketHistory(saved, "assigned_agent", null, assignedAgent.getFullName()));
        return toResponse(saved, true);
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> findAll(Long userId, String query) {
        List<Ticket> tickets;
        if (userId != null) {
            tickets = ticketRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        } else {
            tickets = findAllForQuery(query);
        }
        return tickets.stream().map(ticket -> toResponse(ticket, false)).toList();
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> findAll(Long userId, Long agentId, String query) {
        List<Ticket> tickets;
        if (agentId != null) {
            tickets = ticketRepository.findByAssignedAgentIdOrderByUpdatedAtDesc(agentId);
        } else if (userId != null) {
            tickets = ticketRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        } else if (StringUtils.hasText(query)) {
            String q = query.trim();
            tickets = ticketRepository
                    .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrderByUpdatedAtDesc(q, q, q);
        } else {
            tickets = ticketRepository.findAllByOrderByUpdatedAtDesc();
        }
        return tickets.stream().map(ticket -> toResponse(ticket, false)).toList();
    }

    private List<Ticket> findAllForQuery(String query) {
        if (StringUtils.hasText(query)) {
            String q = query.trim();
            return ticketRepository
                    .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrderByUpdatedAtDesc(q, q, q);
        }
        return ticketRepository.findAllByOrderByUpdatedAtDesc();
    }

    @Transactional(readOnly = true)
    public TicketResponse findById(Long id) {
        return toResponse(getTicket(id), true);
    }

    @Transactional
    public TicketResponse update(Long id, UpdateTicketRequest request) {
        Ticket ticket = getTicket(id);
        applyStringChange(ticket, "title", ticket.getTitle(), request.title(), ticket::setTitle);
        applyStringChange(ticket, "category", ticket.getCategory(), request.category(), ticket::setCategory);
        applyStringChange(ticket, "description", ticket.getDescription(), request.description(), ticket::setDescription);
        applyStringChange(ticket, "priority", ticket.getPriority(), request.priority(), value -> ticket.setPriority(normalizePriority(value)));

        if (request.statusId() != null && !Objects.equals(ticket.getStatus().getId(), request.statusId())) {
            TicketStatus newStatus = statusRepository.findById(request.statusId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ticket status not found"));
            String oldStatus = ticket.getStatus().getName();
            ticket.setStatus(newStatus);
            historyRepository.save(new TicketHistory(ticket, "status", oldStatus, newStatus.getName()));
        } else if (StringUtils.hasText(request.statusName())) {
            String nextName = request.statusName().trim().toUpperCase().replace(" ", "_");
            if (!Objects.equals(ticket.getStatus().getName(), nextName)) {
                TicketStatus newStatus = statusRepository.findByName(nextName)
                        .orElseThrow(() -> new ResourceNotFoundException("Ticket status not found"));
                String oldStatus = ticket.getStatus().getName();
                ticket.setStatus(newStatus);
                historyRepository.save(new TicketHistory(ticket, "status", oldStatus, newStatus.getName()));
            }
        }

        return toResponse(ticketRepository.save(ticket), true);
    }

    @Transactional
    public void delete(Long id) {
        Ticket ticket = getTicket(id);
        ticketRepository.delete(ticket);
    }

    @Transactional(readOnly = true)
    public List<TicketStatusResponse> statuses() {
        return statusRepository.findAll().stream().map(this::toStatusResponse).toList();
    }

    private Ticket getTicket(Long id) {
        return ticketRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
    }

    private void applyStringChange(Ticket ticket, String field, String oldValue, String newValue, java.util.function.Consumer<String> setter) {
        if (!StringUtils.hasText(newValue) || oldValue.equals(newValue.trim())) {
            return;
        }
        String cleanValue = newValue.trim();
        setter.accept(cleanValue);
        historyRepository.save(new TicketHistory(ticket, field, oldValue, cleanValue));
    }

    private String normalizePriority(String priority) {
        if (!StringUtils.hasText(priority)) {
            return "MEDIUM";
        }
        String value = priority.trim().toUpperCase();
        if ("CRITICAL".equals(value)) {
            value = "URGENT";
        }
        if (!List.of("LOW", "MEDIUM", "HIGH", "URGENT").contains(value)) {
            throw new IllegalArgumentException("Priority must be LOW, MEDIUM, HIGH, or URGENT");
        }
        return value;
    }

    private AppUser selectLeastLoadedAgent() {
        List<AppUser> agents = userRepository.findByRoleAndAccountStatusOrderByFullNameAsc("AGENT", "Active");
        if (agents.isEmpty()) {
            throw new IllegalArgumentException("No active support agents are available for assignment");
        }
        return agents.stream()
                .min(java.util.Comparator
                        .comparingLong((AppUser agent) -> ticketRepository.countByAssignedAgentIdAndStatusNameNot(agent.getId(), "CLOSED"))
                        .thenComparing(AppUser::getId))
                .orElseThrow();
    }

    private TicketResponse toResponse(Ticket ticket, boolean includeHistory) {
        List<TicketHistoryResponse> history = includeHistory
                ? historyRepository.findByTicketIdOrderByChangedAtDesc(ticket.getId()).stream().map(this::toHistoryResponse).toList()
                : List.of();
        return new TicketResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getCategory(),
                ticket.getDescription(),
                ticket.getPriority(),
                toStatusResponse(ticket.getStatus()),
                ticket.getUser().getId(),
                ticket.getUser().getFullName(),
                ticket.getAssignedAgent() == null ? null : ticket.getAssignedAgent().getId(),
                ticket.getAssignedAgent() == null ? "Unassigned" : ticket.getAssignedAgent().getFullName(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                history);
    }

    private TicketStatusResponse toStatusResponse(TicketStatus status) {
        return new TicketStatusResponse(status.getId(), status.getName(), status.getDescription());
    }

    private TicketHistoryResponse toHistoryResponse(TicketHistory history) {
        return new TicketHistoryResponse(
                history.getId(),
                history.getFieldName(),
                history.getOldValue(),
                history.getNewValue(),
                history.getChangedAt());
    }
}

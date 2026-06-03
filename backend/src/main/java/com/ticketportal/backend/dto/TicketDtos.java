package com.ticketportal.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class TicketDtos {
    private TicketDtos() {
    }

    public record CreateTicketRequest(
            @NotNull Long userId,
            @NotBlank @Size(max = 140) String title,
            @NotBlank @Size(max = 80) String category,
            @NotBlank @Size(max = 4000) String description,
            @Size(max = 20) String priority) {
    }

    public record UpdateTicketRequest(
            @Size(max = 140) String title,
            @Size(max = 80) String category,
            @Size(max = 4000) String description,
            @Size(max = 20) String priority,
            Long statusId,
            @Size(max = 40) String statusName) {
    }

    public record TicketStatusResponse(Long id, String name, String description) {
    }

    public record TicketHistoryResponse(Long id, String fieldName, String oldValue, String newValue, Instant changedAt) {
    }

    public record TicketResponse(
            Long id,
            String title,
            String category,
            String description,
            String priority,
            TicketStatusResponse status,
            Long userId,
            String customerName,
            Long assignedAgentId,
            String assignedAgent,
            Instant createdAt,
            Instant updatedAt,
            List<TicketHistoryResponse> history) {
    }
}

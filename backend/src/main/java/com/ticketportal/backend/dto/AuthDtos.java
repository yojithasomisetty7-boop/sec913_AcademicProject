package com.ticketportal.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank @Size(min = 2, max = 80) String fullName,
            @NotBlank @Size(min = 3, max = 60) String username,
            @NotBlank @Email @Size(max = 120) String email,
            @Size(max = 30) String phone,
            @NotBlank @Size(min = 8, max = 100) String password,
            @Size(max = 20) String gender,
            @Size(max = 500) String profileImageUrl,
            Boolean termsAccepted) {
    }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password,
            String role,
            Boolean rememberMe) {
    }

    public record UserResponse(
            Long id,
            String name,
            String fullName,
            String username,
            String email,
            String phone,
            String role,
            String department,
            String gender,
            String profileImageUrl,
            String status,
            String accountStatus,
            Instant createdAt) {
    }

    public record AuthResponse(UserResponse user, String token) {
    }

    public record UpdateProfileRequest(
            @NotBlank @Size(min = 2, max = 80) String name,
            @NotBlank @Email @Size(max = 120) String email,
            @Size(max = 30) String phone,
            @Size(max = 20) String gender,
            @Size(max = 500) String profileImageUrl) {
    }

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 8, max = 100) String newPassword) {
    }

    public record CreateAgentRequest(
            @NotBlank @Size(min = 2, max = 80) String name,
            @NotBlank @Email @Size(max = 120) String email,
            @Size(max = 30) String phone,
            @NotBlank @Size(min = 8, max = 100) String password,
            @Size(max = 80) String department) {
    }

    public record UpdateUserRequest(
            @Size(max = 80) String name,
            @Email @Size(max = 120) String email,
            @Size(max = 30) String phone,
            @Size(max = 80) String department) {
    }

    public record UserStatusRequest(@NotBlank String status) {
    }

    public record UserRoleRequest(@NotBlank String role) {
    }
}

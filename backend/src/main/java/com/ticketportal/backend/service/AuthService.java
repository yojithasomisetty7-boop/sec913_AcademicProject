package com.ticketportal.backend.service;

import com.ticketportal.backend.dto.AuthDtos.AuthResponse;
import com.ticketportal.backend.dto.AuthDtos.ChangePasswordRequest;
import com.ticketportal.backend.dto.AuthDtos.CreateAgentRequest;
import com.ticketportal.backend.dto.AuthDtos.LoginRequest;
import com.ticketportal.backend.dto.AuthDtos.RegisterRequest;
import com.ticketportal.backend.dto.AuthDtos.UpdateProfileRequest;
import com.ticketportal.backend.dto.AuthDtos.UpdateUserRequest;
import com.ticketportal.backend.dto.AuthDtos.UserResponse;
import com.ticketportal.backend.entity.AppUser;
import com.ticketportal.backend.exception.ResourceNotFoundException;
import com.ticketportal.backend.repository.AppUserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AuthService {
    private final AppUserRepository userRepository;

    public AuthService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (!Boolean.TRUE.equals(request.termsAccepted())) {
            throw new IllegalArgumentException("Terms and conditions must be accepted");
        }
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException("Email is already registered");
        }
        if (userRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new IllegalArgumentException("Username is already taken");
        }
        AppUser user = new AppUser();
        user.setFullName(request.fullName().trim());
        user.setUsername(request.username().trim().toLowerCase(Locale.ROOT));
        user.setEmail(request.email().trim().toLowerCase());
        user.setPhone(clean(request.phone()));
        user.setRole("CUSTOMER");
        user.setDepartment("Customer");
        user.setGender(clean(request.gender()));
        user.setProfileImageUrl(clean(request.profileImageUrl()));
        user.setAccountStatus("Active");
        user.setPasswordHash(hash(request.password()));
        AppUser saved = userRepository.save(user);
        return new AuthResponse(toResponse(saved), token(saved));
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        AppUser user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!user.getPasswordHash().equals(hash(request.password()))) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        if (!"Active".equalsIgnoreCase(user.getAccountStatus())) {
            throw new IllegalArgumentException("This account is not active. Contact an administrator.");
        }
        if (StringUtils.hasText(request.role()) && !normalizeRole(request.role()).equals(user.getRole())) {
            throw new IllegalArgumentException("Invalid credentials for the selected role.");
        }
        return new AuthResponse(toResponse(user), token(user));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getUsers() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public UserResponse createAgent(CreateAgentRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException("Email is already registered");
        }
        String username = uniqueUsername(request.email().substring(0, request.email().indexOf('@')));
        AppUser user = new AppUser();
        user.setFullName(request.name().trim());
        user.setUsername(username);
        user.setEmail(request.email().trim().toLowerCase(Locale.ROOT));
        user.setPhone(clean(request.phone()));
        user.setPasswordHash(hash(request.password()));
        user.setRole("AGENT");
        user.setDepartment(StringUtils.hasText(request.department()) ? request.department().trim() : "Technical Support");
        user.setAccountStatus("Active");
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        AppUser user = getUser(id);
        if (StringUtils.hasText(request.email())
                && !user.getEmail().equalsIgnoreCase(request.email())
                && userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException("Another user already uses this email");
        }
        if (StringUtils.hasText(request.name())) {
            user.setFullName(request.name().trim());
        }
        if (StringUtils.hasText(request.email())) {
            user.setEmail(request.email().trim().toLowerCase(Locale.ROOT));
        }
        user.setPhone(clean(request.phone()));
        if (StringUtils.hasText(request.department())) {
            user.setDepartment(request.department().trim());
        }
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateProfile(Long id, UpdateProfileRequest request) {
        AppUser user = getUser(id);
        if (!user.getEmail().equalsIgnoreCase(request.email()) && userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException("Another user already uses this email");
        }
        user.setFullName(request.name().trim());
        user.setEmail(request.email().trim().toLowerCase(Locale.ROOT));
        user.setPhone(clean(request.phone()));
        user.setGender(clean(request.gender()));
        user.setProfileImageUrl(clean(request.profileImageUrl()));
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void changePassword(Long id, ChangePasswordRequest request) {
        AppUser user = getUser(id);
        if (!user.getPasswordHash().equals(hash(request.currentPassword()))) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        user.setPasswordHash(hash(request.newPassword()));
        userRepository.save(user);
    }

    @Transactional
    public UserResponse updateStatus(Long id, String status) {
        AppUser user = getUser(id);
        String cleanStatus = normalizeStatus(status);
        user.setAccountStatus(cleanStatus);
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateRole(Long id, String role) {
        AppUser user = getUser(id);
        String normalizedRole = normalizeRole(role);
        user.setRole(normalizedRole);
        if (!StringUtils.hasText(user.getDepartment())) {
            user.setDepartment(switch (normalizedRole) {
                case "AGENT" -> "Technical Support";
                case "ADMIN" -> "Operations";
                default -> "Customer";
            });
        }
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse deleteUser(Long id) {
        AppUser user = getUser(id);
        user.setAccountStatus("Deleted");
        return toResponse(userRepository.save(user));
    }

    public UserResponse toResponse(AppUser user) {
        String role = user.getRole() == null ? "customer" : user.getRole().toLowerCase(Locale.ROOT);
        String status = user.getAccountStatus() == null ? "Active" : user.getAccountStatus();
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getFullName(),
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                role,
                user.getDepartment(),
                user.getGender(),
                user.getProfileImageUrl(),
                status,
                status,
                user.getCreatedAt());
    }

    private AppUser getUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private String clean(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String uniqueUsername(String base) {
        String candidate = base.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "");
        if (candidate.length() < 3) {
            candidate = "agent";
        }
        String next = candidate;
        int suffix = 1;
        while (userRepository.existsByUsernameIgnoreCase(next)) {
            next = candidate + suffix++;
        }
        return next;
    }

    private String normalizeRole(String role) {
        String value = role.trim().toUpperCase(Locale.ROOT);
        if (!List.of("CUSTOMER", "AGENT", "ADMIN").contains(value)) {
            throw new IllegalArgumentException("Role must be CUSTOMER, AGENT, or ADMIN");
        }
        return value;
    }

    private String normalizeStatus(String status) {
        String value = status.trim();
        if (List.of("Active", "Suspended", "Deleted").stream().noneMatch(item -> item.equalsIgnoreCase(value))) {
            throw new IllegalArgumentException("Status must be Active, Suspended, or Deleted");
        }
        return value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1).toLowerCase(Locale.ROOT);
    }

    private String token(AppUser user) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString((user.getId() + ":" + Instant.now() + ":" + UUID.randomUUID())
                        .getBytes(StandardCharsets.UTF_8));
    }

    private String hash(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(("ticket-portal:" + raw).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }
}

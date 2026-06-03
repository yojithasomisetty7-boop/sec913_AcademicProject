package com.ticketportal.backend.controller;

import com.ticketportal.backend.dto.AuthDtos.ChangePasswordRequest;
import com.ticketportal.backend.dto.AuthDtos.CreateAgentRequest;
import com.ticketportal.backend.dto.AuthDtos.UpdateProfileRequest;
import com.ticketportal.backend.dto.AuthDtos.UpdateUserRequest;
import com.ticketportal.backend.dto.AuthDtos.UserResponse;
import com.ticketportal.backend.dto.AuthDtos.UserRoleRequest;
import com.ticketportal.backend.dto.AuthDtos.UserStatusRequest;
import com.ticketportal.backend.service.AuthService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping
    public List<UserResponse> users() {
        return authService.getUsers();
    }

    @PostMapping("/agents")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createAgent(@Valid @RequestBody CreateAgentRequest request) {
        return authService.createAgent(request);
    }

    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return authService.updateUser(id, request);
    }

    @PutMapping("/{id}/profile")
    public UserResponse updateProfile(@PathVariable Long id, @Valid @RequestBody UpdateProfileRequest request) {
        return authService.updateProfile(id, request);
    }

    @PutMapping("/{id}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@PathVariable Long id, @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(id, request);
    }

    @PatchMapping("/{id}/status")
    public UserResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UserStatusRequest request) {
        return authService.updateStatus(id, request.status());
    }

    @PatchMapping("/{id}/role")
    public UserResponse updateRole(@PathVariable Long id, @Valid @RequestBody UserRoleRequest request) {
        return authService.updateRole(id, request.role());
    }

    @DeleteMapping("/{id}")
    public UserResponse deleteUser(@PathVariable Long id) {
        return authService.deleteUser(id);
    }
}

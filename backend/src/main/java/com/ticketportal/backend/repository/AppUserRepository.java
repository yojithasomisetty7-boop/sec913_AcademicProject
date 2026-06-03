package com.ticketportal.backend.repository;

import com.ticketportal.backend.entity.AppUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByUsernameIgnoreCase(String username);

    Optional<AppUser> findByEmailIgnoreCase(String email);

    java.util.List<AppUser> findByRoleAndAccountStatusOrderByFullNameAsc(String role, String accountStatus);
}

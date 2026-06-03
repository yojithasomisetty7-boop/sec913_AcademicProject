package com.ticketportal.backend.config;

import com.ticketportal.backend.entity.TicketStatus;
import com.ticketportal.backend.entity.AppUser;
import com.ticketportal.backend.repository.AppUserRepository;
import com.ticketportal.backend.repository.TicketStatusRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final TicketStatusRepository statusRepository;
    private final AppUserRepository userRepository;

    public DataSeeder(TicketStatusRepository statusRepository, AppUserRepository userRepository) {
        this.statusRepository = statusRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        List<String> defaults = List.of("OPEN", "IN_PROGRESS", "WAITING_ON_CUSTOMER", "RESOLVED", "CLOSED");
        defaults.forEach(name -> statusRepository.findByName(name)
                .orElseGet(() -> statusRepository.save(new TicketStatus(null, name, humanize(name)))));
        seedUser("Aarav Mehta", "customer", "customer@demo.com", "+91 98765 43210", "CUSTOMER", "Customer");
        seedUser("Nisha Rao", "agent", "agent@demo.com", "+91 99887 77665", "AGENT", "Technical Support");
        seedUser("Devika Sharma", "admin", "admin@demo.com", "+91 91234 56780", "ADMIN", "Operations");
    }

    private String humanize(String value) {
        return value.replace("_", " ").toLowerCase();
    }

    private void seedUser(String name, String username, String email, String phone, String role, String department) {
        userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            AppUser user = new AppUser();
            user.setFullName(name);
            user.setUsername(username);
            user.setEmail(email);
            user.setPhone(phone);
            user.setRole(role);
            user.setDepartment(department);
            user.setAccountStatus("Active");
            user.setPasswordHash(hash("password123"));
            return userRepository.save(user);
        });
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

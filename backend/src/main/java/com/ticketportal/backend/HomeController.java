package com.ticketportal.backend;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HomeController {

    @GetMapping("/")
    public HealthResponse home() {
        return new HealthResponse("Customer Support Ticketing Portal SQL service running");
    }

    public record HealthResponse(String message) {
    }
}

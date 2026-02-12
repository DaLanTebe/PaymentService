package com.payment.paymentservice.controller;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class AuthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "Payment Service");
    }

    @GetMapping("/info")
    public Map<String, String> info() {
        return Map.of(
                "name", "Payment Service",
                "version", "1.0.0",
                "description", "Payment processing service with Keycloak auth"
        );
    }
}

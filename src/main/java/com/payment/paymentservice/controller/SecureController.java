package com.payment.paymentservice.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/secure")
public class SecureController {

    @GetMapping("/hello")
    public Map<String, String> hello(@AuthenticationPrincipal Jwt jwt) {
        return Map.of(
                "message", "Hello from secure endpoint!",
                "user", jwt.getSubject(),
                "username", jwt.getClaimAsString("preferred_username"),
                "roles", jwt.getClaimAsString("roles")
        );
    }

    @GetMapping("/user")
    @PreAuthorize("hasRole('USER')")
    public Map<String, String> userOnly(@AuthenticationPrincipal Jwt jwt) {
        return Map.of(
                "message", "This endpoint requires USER role",
                "user", jwt.getClaimAsString("preferred_username")
        );
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> adminOnly(@AuthenticationPrincipal Jwt jwt) {
        return Map.of(
                "message", "This endpoint requires ADMIN role",
                "user", jwt.getClaimAsString("preferred_username")
        );
    }

    @GetMapping("/userinfo")
    public Map<String, Object> getUserInfo(@AuthenticationPrincipal Jwt jwt) {
        return Map.of(
                "subject", jwt.getSubject(),
                "username", jwt.getClaimAsString("preferred_username"),
                "email", jwt.getClaimAsString("email"),
                "given_name", jwt.getClaimAsString("given_name"),
                "family_name", jwt.getClaimAsString("family_name"),
                "roles", jwt.getClaimAsString("roles"),
                "issued_at", jwt.getIssuedAt(),
                "expires_at", jwt.getExpiresAt(),
                "token", jwt.getTokenValue().substring(0, 50) + "..."
        );
    }
}

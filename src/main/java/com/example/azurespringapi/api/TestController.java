package com.example.azurespringapi.api;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class TestController {

    @GetMapping("/")
    public Map<String, String> root() {
        return Map.of("message", "Spring API is running");
    }

    @GetMapping("/public/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "app", "azure-spring-api");
    }

    @GetMapping("/public/test")
    public Map<String, String> test() {
        return Map.of("status", "ok", "app", "azure-spring-api");
    }

    @GetMapping("/api/me")
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        return Map.of(
            "subject", jwt.getSubject(),
            "issuer", jwt.getIssuer().toString(),
            "audience", jwt.getAudience(),
            "claims", jwt.getClaims()
        );
    }
}

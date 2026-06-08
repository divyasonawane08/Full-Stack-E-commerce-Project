package com.ecommerce.backend.security;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

import java.util.Map;

@RestController
@RequestMapping("/api/debug")
public class DebugController {

    private final JwtService jwtService;

    public DebugController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @GetMapping("/me")
    public Object me(Authentication authentication, @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String username = authentication != null ? authentication.getName() : null;
        Object principal = authentication != null ? authentication.getPrincipal() : null;

        Map<String, Object> claims = null;
        String token = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            try {
                // use public helper
                claims = jwtService.parseClaims(token);
            } catch (Exception ex) {
                claims = Map.of("error", ex.getMessage());
            }
        }

        return Map.of(
                "username", username,
                "principal", principal,
                "tokenPresent", token != null,
                "claims", claims
        );
    }
}

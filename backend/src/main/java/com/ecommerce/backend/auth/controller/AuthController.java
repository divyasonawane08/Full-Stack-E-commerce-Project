package com.ecommerce.backend.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.ecommerce.backend.auth.dto.AuthResponse;
import com.ecommerce.backend.auth.dto.LoginRequest;
import com.ecommerce.backend.auth.dto.RegisterRequest;
import com.ecommerce.backend.auth.entity.User;
import com.ecommerce.backend.auth.service.UserService;
import com.ecommerce.backend.security.JwtService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        User saved = userService.register(request);
        String token = jwtService.generateToken(saved.getUsername(), saved.getRole());
        return ResponseEntity.ok(new AuthResponse(token, saved));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        User authenticatedUser = userService.authenticate(request);
        String token = jwtService.generateToken(authenticatedUser.getUsername(), authenticatedUser.getRole());
        return ResponseEntity.ok(new AuthResponse(token, authenticatedUser));
    }
}

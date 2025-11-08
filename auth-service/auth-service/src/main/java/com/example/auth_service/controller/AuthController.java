package com.example.auth_service.controller;

import com.example.auth_service.dto.LoginRequest;
import com.example.auth_service.model.User;
import com.example.auth_service.repository.UserRepository;
import com.example.auth_service.service.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j  // <-- enables log.info(), log.error(), etc.
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final UserRepository repo;
    private final PasswordEncoder encoder;

    @PostMapping("/register")
    public String register(@RequestBody LoginRequest req) {
        log.info("Received registration request for username: {}", req.getUsername());

        if (repo.findByUsername(req.getUsername()).isPresent()) {
            log.warn("Registration failed: User '{}' already exists", req.getUsername());
            return "User already exists";
        }

        User user = User.builder()
                .username(req.getUsername())
                .password(encoder.encode(req.getPassword()))
                .build();

        repo.save(user);
        log.info("User '{}' registered successfully", req.getUsername());
        return "User registered successfully";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest req) {
        log.info("Login attempt for username: {}", req.getUsername());
        try {
            authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
            );
            String token = jwtService.generateToken(req.getUsername());
            log.info("Login successful for username: {}", req.getUsername());
            return token;

        } catch (AuthenticationException e) {
            log.error("Login failed for username: {} - {}", req.getUsername(), e.getMessage());
            throw new RuntimeException("Invalid username or password");
        }
    }
}


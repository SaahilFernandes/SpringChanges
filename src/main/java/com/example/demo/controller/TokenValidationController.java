package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.TokenService;
import com.example.demo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Authentication – Profile") // Updated Tag for clarity
public class TokenValidationController {

    private final TokenService tokenService;
    private final UserService userService; // <-- 1. Inject UserService

    public TokenValidationController(TokenService tokenService, UserService userService) {
        this.tokenService = tokenService;
        this.userService = userService;
    }

    @Operation(summary = "Get current authenticated user's profile")
    @GetMapping("/auth")
    // 2. Change the return type from String to UserDetails
    public ResponseEntity<UserDetails> getAuthenticatedUser(
            @RequestHeader(value = "Authorization") String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // It's better to throw an exception that an advice controller can handle
            throw new RuntimeException("Missing or invalid Authorization header");
        }

        String token = authHeader.substring(7);

        if (!tokenService.validateToken(token)) {
            throw new RuntimeException("Invalid or expired token");
        }

        String username = tokenService.getUsername(token);

        // 3. Fetch the full user details from the database
        UserDetails userDetails = userService.loadUserByUsername(username);

        // 4. Return the entire User object as JSON
        return ResponseEntity.ok(userDetails);
    }
}
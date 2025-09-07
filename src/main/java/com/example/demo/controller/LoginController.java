package com.example.demo.controller;

import com.example.demo.exception.InvalidCredentialsException;
import com.example.demo.model.AuthResponse;
import com.example.demo.model.User;
import com.example.demo.service.TokenService;
import com.example.demo.service.UserService;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "Authentication – Login")
public class LoginController {

    private final UserService userService;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    public LoginController(UserService userService,
                           TokenService tokenService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
    }

    @Operation(summary = "Login and get JWT token")
    @RateLimiter(name = "loginLimiter", fallbackMethod = "rateLimitFallback")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody User req, HttpServletResponse response) {
        log.info("Login attempt for username='{}'", req.getUsername());

        return userService.findByUsername(req.getUsername())
                .map(user -> {
                    if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
                        log.warn("Wrong password for username='{}'", req.getUsername());
                        throw new InvalidCredentialsException("Invalid username or password");
                    }

                    String accessToken = tokenService.generateToken(user.getUsername());
                    String refreshToken = tokenService.generateRefreshToken(user.getUsername());

                    ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", refreshToken)
                            .httpOnly(true)
                            // .secure(true) // Correctly disabled for local dev
                            .path("/")
                            // ✅ FINAL FIX: Change the SameSite policy to "Lax".
                            .sameSite("Lax")
                            .maxAge(7 * 24 * 60 * 60)
                            .build();

                    response.addHeader("Set-Cookie", refreshCookie.toString());
                    log.info("Login successful for username='{}'", user.getUsername());

                    return ResponseEntity.ok(new AuthResponse(accessToken, refreshToken, user));
                })
                .orElseThrow(() -> {
                    log.warn("User '{}' not found", req.getUsername());
                    return new InvalidCredentialsException("User not registered");
                });
    }

    public ResponseEntity<Map<String, String>> rateLimitFallback(User req, HttpServletResponse response, RequestNotPermitted ex) {
        return ResponseEntity
                .status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Map.of("error", "Too many failed login attempts. Please try again later."));
    }
}
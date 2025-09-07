package com.example.demo.model;

public class AuthResponse {
    private String token;
    private String refreshToken;
    private User user; // ✅ ADDED: The full user object

    // ✅ UPDATED: The constructor to include the user
    public AuthResponse(String token, String refreshToken, User user) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.user = user;
    }

    // Standard getters
    public String getToken() {
        return token;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    // ✅ ADDED: Getter for the user
    public User getUser() {
        return user;
    }
}
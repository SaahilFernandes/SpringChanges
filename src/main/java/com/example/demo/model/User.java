package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "users")
@JsonIgnoreProperties({
        // These are handled by the UserDetails interface and don't need to be in JSON responses.
        "enabled",
        "accountNonExpired",
        "credentialsNonExpired",
        "authorities",
        "accountNonLocked"
})
public class User implements UserDetails {

    @Id
    @Column(nullable = false, unique = true)
    @NotBlank(message = "Username cannot be blank")
    @Schema(example = "saagar", description = "Username must be alphabetic and 3–20 characters")
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
    @Pattern(regexp = "^[A-Za-z]+$", message = "Username must contain only alphabets")
    private String username;

    @Column(nullable = false)
    @NotBlank(message = "Password cannot be blank")
    @Schema(example = "Pass@123", description = "Password must be at least 6 characters with a special character")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    @Pattern(regexp = "^(?=.*[!@#$%^&*()_+\\-={}|\\[\\]:\";'<>?,./]).+$",
            message = "Password must contain at least one special character")
    private String password;

    // ✅ --- ADDED NEW FIELDS ---
    @Column(nullable = false)
    @NotBlank(message = "Full name cannot be blank")
    @Schema(example = "Saagar Fernandes", description = "User's full name")
    private String fullName;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Please provide a valid email address")
    @Schema(example = "saagar@example.com", description = "User's email address")
    private String email;
    // ✅ --- END OF NEW FIELDS ---

    @Enumerated(EnumType.STRING)
    private Role role;

    // --- Constructors ---
    public User() {
    }

    public User(String username, String password, String fullName, String email, Role role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    // --- Getters and Setters ---
    @Override
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    @Override
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    // ✅ --- GETTERS AND SETTERS FOR NEW FIELDS ---
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    // --- UserDetails Interface Methods ---
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (role == null) {
            return Collections.emptyList();
        }
        return List.of(new SimpleGrantedAuthority(role.name()));
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
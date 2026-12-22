package com.concerthub.domain.entity;

import com.concerthub.domain.enums.UserRole;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected User() {
    }

    public User(String fullName, String email, String passwordHash) {

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "Ad soyad boş olamaz."
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "E-posta boş olamaz."
            );
        }

        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "Parola özeti boş olamaz."
            );
        }

        this.fullName = fullName.trim();
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.passwordHash = passwordHash;
        this.role = UserRole.USER;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public void changePassword(String newPasswordHash) {
        Objects.requireNonNull(newPasswordHash);

        if (newPasswordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "Yeni parola özeti boş olamaz."
            );
        }

        this.passwordHash = newPasswordHash;
    }
}
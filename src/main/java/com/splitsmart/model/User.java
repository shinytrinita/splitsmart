package com.splitsmart.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class User {

    private final String userId;
    private String name;
    private String email;
    private String phone;
    private String passwordHash;
    private final LocalDateTime createdAt;

    public User(String name, String email, String phone,
                String passwordHash) {
        this.userId = UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.createdAt = LocalDateTime.now();
    }
    public User(String userId, String name, String email,
            String phone, String passwordHash,
            LocalDateTime createdAt) {

    this.userId = userId;
    this.name = name;
    this.email = email;
    this.phone = phone;
    this.passwordHash = passwordHash;
    this.createdAt = createdAt;
}

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}

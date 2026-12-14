package com.clothify.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * ============================================================================
 * Phase 1: Core Application Setup and Design
 * Identify user entity (User class with attributes like username, password, email, phone)
 * Implement class structure with constructors and methods
 * 
 * Candidate Name : GOVIND KUMAR
 * Candidate Reg. No.: 26MCAD17
 * Copyright (c) 2026 GOVIND KUMAR. All rights reserved.
 * ============================================================================
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    // Attributes required for User entity
    private Long id;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String phone;
    private String role; // "CUSTOMER" or "ADMIN"
    private LocalDateTime createdAt;

    /**
     * Default No-argument Constructor
     */
    public User() {
        this.createdAt = LocalDateTime.now();
        this.role = "CUSTOMER";
    }

    /**
     * Parameterized Constructor (Core fields)
     */
    public User(String username, String password) {
        this();
        this.username = username;
        this.password = password;
    }

    /**
     * Overloaded Parameterized Constructor (Registration fields)
     */
    public User(String username, String password, String fullName, String email, String phone) {
        this(username, password);
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    /**
     * Full Parameterized Constructor (Entity instantiation with ID & role)
     */
    public User(Long id, String username, String password, String fullName, String email, String phone, String role) {
        this(username, password, fullName, email, phone);
        this.id = id;
        if (role != null && !role.trim().isEmpty()) {
            this.role = role;
        }
    }

    // =========================================================================
    // Getters and Setters (Encapsulation)
    // =========================================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", role='" + role + '\'' +
                ", createdAt=" + createdAt +
                ", candidate='GOVIND KUMAR (26MCAD17)'" +
                '}';
    }
}

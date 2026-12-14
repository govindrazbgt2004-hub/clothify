package com.clothify.service;

import com.clothify.exception.AuthenticationException;
import com.clothify.exception.InvalidUserInputException;
import com.clothify.model.User;
import com.clothify.validation.BasicStringValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * ============================================================================
 * Phase 2: Structured Programming and Reliability
 * Implementation of IUserService with try-catch and custom exception handling
 * 
 * Candidate Name : GOVIND KUMAR
 * Candidate Reg. No.: 26MCAD17
 * Copyright (c) 2026 GOVIND KUMAR. All rights reserved.
 * ============================================================================
 */
public class UserServiceImpl implements IUserService {

    // Thread-safe in-memory store for standalone runtime
    private static final Map<String, User> USERS_BY_USERNAME = new ConcurrentHashMap<>();
    private static final Map<String, User> USERS_BY_EMAIL = new ConcurrentHashMap<>();
    private static final AtomicLong ID_GENERATOR = new AtomicLong(100);

    // Static initializer with default candidate test user
    static {
        User defaultCandidate = new User(
                1L,
                "govind_kumar",
                "Password@123",
                "GOVIND KUMAR",
                "govindrazbgt2004@gmail.com",
                "+91 98765 43210",
                "ADMIN"
        );
        USERS_BY_USERNAME.put(defaultCandidate.getUsername().toLowerCase(), defaultCandidate);
        USERS_BY_EMAIL.put(defaultCandidate.getEmail().toLowerCase(), defaultCandidate);

        User demoCustomer = new User(
                2L,
                "aarav_sharma",
                "Clothify2026",
                "Aarav Sharma",
                "aarav.sharma@example.com",
                "+91 98765 12345",
                "CUSTOMER"
        );
        USERS_BY_USERNAME.put(demoCustomer.getUsername().toLowerCase(), demoCustomer);
        USERS_BY_EMAIL.put(demoCustomer.getEmail().toLowerCase(), demoCustomer);
    }

    @Override
    public void validateUserInput(String username, String password, String email, String phone)
            throws InvalidUserInputException {
        
        // 1. Validate Username
        if (BasicStringValidator.isBlank(username)) {
            throw new InvalidUserInputException("username", "Username cannot be empty or null.");
        }
        if (!BasicStringValidator.validateUsername(username)) {
            throw new InvalidUserInputException("username", 
                    "Username must be 3-20 characters and contain only letters, numbers, or underscores.");
        }

        // 2. Validate Password
        if (BasicStringValidator.isBlank(password)) {
            throw new InvalidUserInputException("password", "Password cannot be empty.");
        }
        if (!BasicStringValidator.validatePassword(password)) {
            throw new InvalidUserInputException("password", "Password must be at least 6 characters long.");
        }

        // 3. Validate Email
        if (BasicStringValidator.isBlank(email)) {
            throw new InvalidUserInputException("email", "Email address is required.");
        }
        if (!BasicStringValidator.validateEmail(email)) {
            throw new InvalidUserInputException("email", "Please provide a valid email format (e.g., user@domain.com).");
        }

        // 4. Validate Phone (optional)
        if (!BasicStringValidator.validatePhone(phone)) {
            throw new InvalidUserInputException("phone", "Please provide a valid 10-digit Indian phone number.");
        }
    }

    @Override
    public User registerUser(User user) throws InvalidUserInputException {
        if (user == null) {
            throw new InvalidUserInputException("user", "User object cannot be null.");
        }

        try {
            // Validate all input fields
            validateUserInput(user.getUsername(), user.getPassword(), user.getEmail(), user.getPhone());

            String userKey = user.getUsername().trim().toLowerCase();
            String emailKey = user.getEmail().trim().toLowerCase();

            // Duplicate checks
            if (USERS_BY_USERNAME.containsKey(userKey)) {
                throw new InvalidUserInputException("username", "Username '" + user.getUsername() + "' is already registered.");
            }
            if (USERS_BY_EMAIL.containsKey(emailKey)) {
                throw new InvalidUserInputException("email", "Email address '" + user.getEmail() + "' is already in use.");
            }

            // Assign unique ID
            if (user.getId() == null) {
                user.setId(ID_GENERATOR.incrementAndGet());
            }

            // Persist
            USERS_BY_USERNAME.put(userKey, user);
            USERS_BY_EMAIL.put(emailKey, user);

            System.out.println("[Clothify UserServiceImpl] Successfully registered user: " + user.getUsername() + " (ID: " + user.getId() + ")");
            return user;

        } catch (InvalidUserInputException ex) {
            System.err.println("[Clothify UserServiceImpl] Input validation error: " + ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            System.err.println("[Clothify UserServiceImpl] Unexpected error during registration: " + ex.getMessage());
            throw new InvalidUserInputException("general", "Internal error processing registration: " + ex.getMessage(), ex);
        }
    }

    @Override
    public User authenticateUser(String usernameOrEmail, String password) throws AuthenticationException {
        if (BasicStringValidator.isBlank(usernameOrEmail) || BasicStringValidator.isBlank(password)) {
            throw new AuthenticationException("Username/Email and password cannot be blank.");
        }

        String searchKey = usernameOrEmail.trim().toLowerCase();
        User user = USERS_BY_USERNAME.get(searchKey);
        if (user == null) {
            user = USERS_BY_EMAIL.get(searchKey);
        }

        if (user == null) {
            throw new AuthenticationException("User account not found. Please check your credentials or register.");
        }

        if (!user.getPassword().equals(password)) {
            throw new AuthenticationException("Invalid password. Please try again.");
        }

        System.out.println("[Clothify UserServiceImpl] User authenticated successfully: " + user.getUsername());
        return user;
    }

    @Override
    public User getUserById(Long userId) {
        if (userId == null) return null;
        for (User u : USERS_BY_USERNAME.values()) {
            if (userId.equals(u.getId())) {
                return u;
            }
        }
        return null;
    }

    @Override
    public User getUserByUsername(String username) {
        if (BasicStringValidator.isBlank(username)) return null;
        return USERS_BY_USERNAME.get(username.trim().toLowerCase());
    }

    @Override
    public List<User> getAllUsers() {
        return new ArrayList<>(USERS_BY_USERNAME.values());
    }
}

package com.clothify.service;

import com.clothify.exception.AuthenticationException;
import com.clothify.exception.InvalidUserInputException;
import com.clothify.model.User;
import java.util.List;

/**
 * ============================================================================
 * Phase 2: Structured Programming and Reliability
 * Create an interface for user operations (e.g., validation/authentication)
 * 
 * Candidate Name : GOVIND KUMAR
 * Candidate Reg. No.: 26MCAD17
 * Copyright (c) 2026 GOVIND KUMAR. All rights reserved.
 * ============================================================================
 */
public interface IUserService {

    /**
     * Validates raw user input values.
     * @throws InvalidUserInputException if any field violates business constraints
     */
    void validateUserInput(String username, String password, String email, String phone)
            throws InvalidUserInputException;

    /**
     * Registers a new user into the persistent memory store.
     * @throws InvalidUserInputException if duplicate username/email or validation failure
     */
    User registerUser(User user) throws InvalidUserInputException;

    /**
     * Authenticates a user with username/email and password.
     * @throws AuthenticationException if credentials do not match
     */
    User authenticateUser(String usernameOrEmail, String password) throws AuthenticationException;

    /**
     * Finds a user by unique identifier.
     */
    User getUserById(Long userId);

    /**
     * Finds a user by username.
     */
    User getUserByUsername(String username);

    /**
     * Lists all registered users.
     */
    List<User> getAllUsers();
}

package com.clothify.exception;

/**
 * ============================================================================
 * Phase 2: Structured Programming and Reliability
 * Implement exception handling for invalid inputs
 * 
 * Candidate Name : GOVIND KUMAR
 * Candidate Reg. No.: 26MCAD17
 * Copyright (c) 2026 GOVIND KUMAR. All rights reserved.
 * ============================================================================
 */
public class InvalidUserInputException extends Exception {
    private static final long serialVersionUID = 1L;

    private final String fieldName;

    public InvalidUserInputException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
    }

    public InvalidUserInputException(String fieldName, String message, Throwable cause) {
        super(message, cause);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}

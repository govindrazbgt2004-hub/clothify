package com.clothify.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * ============================================================================
 * Phase 4: Server-Side Integration and Execution
 * Implement logout and session invalidation
 * 
 * Candidate Name : GOVIND KUMAR
 * Candidate Reg. No.: 26MCAD17
 * Copyright (c) 2026 GOVIND KUMAR. All rights reserved.
 * ============================================================================
 */
@WebServlet(name = "LogoutServlet", urlPatterns = {"/logout", "/api/auth/logout"})
public class LogoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processLogout(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processLogout(request, response);
    }

    private void processLogout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false); // Do not create if null
        if (session != null) {
            System.out.println("[Clothify LogoutServlet] Invalidating session: " + session.getId());
            session.removeAttribute("currentUser");
            session.removeAttribute("sessionUserRole");
            session.invalidate(); // Phase 4 requirement: session invalidation
        }

        // Prevent browser back-button caching
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate"); // HTTP 1.1
        response.setHeader("Pragma", "no-cache"); // HTTP 1.0
        response.setDateHeader("Expires", 0); // Proxies

        String contentType = request.getContentType();
        boolean isJson = contentType != null && contentType.toLowerCase().contains("application/json");

        if (isJson) {
            response.setContentType("application/json");
            response.getWriter().print("{\"success\":true,\"message\":\"Session invalidated successfully.\"}");
        } else {
            response.sendRedirect(request.getContextPath() + "/login.html?loggedOut=true");
        }
    }
}

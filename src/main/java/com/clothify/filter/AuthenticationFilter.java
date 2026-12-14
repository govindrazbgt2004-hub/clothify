package com.clothify.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * ============================================================================
 * Phase 4: Server-Side Integration and Execution
 * Restrict dashboard access without login
 * 
 * Candidate Name : GOVIND KUMAR
 * Candidate Reg. No.: 26MCAD17
 * Copyright (c) 2026 GOVIND KUMAR. All rights reserved.
 * ============================================================================
 */
@WebFilter(
    filterName = "AuthenticationFilter",
    urlPatterns = {"/dashboard.jsp", "/profile.jsp", "/checkout.jsp", "/api/user/*"}
)
public class AuthenticationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println("[Clothify AuthenticationFilter] Initialized - Route guard active");
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);
        boolean isLoggedIn = (session != null && session.getAttribute("currentUser") != null);

        if (!isLoggedIn) {
            System.out.println("[Clothify AuthFilter] Unauthorized access blocked: " + request.getRequestURI());

            String acceptHeader = request.getHeader("Accept");
            boolean isApiCall = (acceptHeader != null && acceptHeader.contains("application/json")) ||
                                request.getRequestURI().contains("/api/");

            if (isApiCall) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().print("{\"success\":false,\"error\":\"Unauthorized. Session missing or expired.\"}");
            } else {
                // Redirect user to login page with query warning
                response.sendRedirect(request.getContextPath() + "/login.html?authError=unauthorized");
            }
            return;
        }

        // Add security response headers
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        chain.doFilter(req, res);
    }

    @Override
    public void destroy() {
        // Cleanup if needed
    }
}

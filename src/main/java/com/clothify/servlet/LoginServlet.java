package com.clothify.servlet;

import com.clothify.exception.AuthenticationException;
import com.clothify.model.User;
import com.clothify.service.IUserService;
import com.clothify.service.UserServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;

/**
 * Phase 4: Server-Side Integration and Execution
 * - Process login using Servlets (GET/POST)
 * - Validate user credentials on server side
 * - Implement session tracking using HttpSession
 *
 * Candidate: GOVIND KUMAR (Reg. No: 26MCAD17)
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private IUserService userService;

    @Override
    public void init() throws ServletException {
        this.userService = new UserServiceImpl();
    }

    /** GET /login — serve login page, or redirect to dashboard if already logged in */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("currentUser") != null) {
            response.sendRedirect("dashboard.jsp");
            return;
        }
        request.getRequestDispatcher("/login.html").forward(request, response);
    }

    /** POST /login — authenticate credentials, create HttpSession, redirect to dashboard */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {
            // Server-side credential validation via UserServiceImpl
            User user = userService.authenticateUser(username, password);

            // Create HttpSession and store authenticated user
            HttpSession session = request.getSession(true);
            session.setAttribute("currentUser", user);
            session.setMaxInactiveInterval(30 * 60); // 30 minutes

            System.out.println("[LoginServlet] User '" + user.getUsername() + "' logged in. Session: " + session.getId());
            response.sendRedirect("dashboard.jsp");

        } catch (AuthenticationException e) {
            response.sendRedirect("login.html?error=" + URLEncoder.encode(e.getMessage(), "UTF-8"));
        }
    }
}

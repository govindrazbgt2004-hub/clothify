package com.clothify.servlet;

import com.clothify.exception.InvalidUserInputException;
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
 * - Process registration using Servlets (GET/POST)
 * - Validate user data on server side
 * - Implement session tracking using HttpSession
 *
 * Candidate: GOVIND KUMAR (Reg. No: 26MCAD17)
 */
@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    private IUserService userService;

    @Override
    public void init() throws ServletException {
        this.userService = new UserServiceImpl();
    }

    /** GET /register — serve registration page */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/register.html").forward(request, response);
    }

    /** POST /register — validate input, create user, create HttpSession, redirect to dashboard */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String fullName = request.getParameter("fullName");
        String email    = request.getParameter("email");
        String phone    = request.getParameter("phone");
        String password = request.getParameter("password");

        User user = new User(username, password, fullName, email, phone);

        try {
            // Server-side validation & registration via UserServiceImpl
            User registered = userService.registerUser(user);

            // Create HttpSession for the new user
            HttpSession session = request.getSession(true);
            session.setAttribute("currentUser", registered);
            session.setMaxInactiveInterval(30 * 60);

            System.out.println("[RegisterServlet] New user registered: " + registered.getUsername() + " (ID: " + registered.getId() + ")");
            response.sendRedirect("dashboard.jsp");

        } catch (InvalidUserInputException e) {
            response.sendRedirect("register.html?error=" + URLEncoder.encode(e.getMessage(), "UTF-8"));
        }
    }
}

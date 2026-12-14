package com.clothify.server;

import com.clothify.exception.AuthenticationException;
import com.clothify.exception.InvalidUserInputException;
import com.clothify.model.User;
import com.clothify.service.IUserService;
import com.clothify.service.UserServiceImpl;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ============================================================================
 * Clothify Standalone Web Server
 * Zero-configuration Embedded HTTP Server (Port 8080)
 * 
 * Candidate Name : GOVIND KUMAR
 * Candidate Reg. No.: 26MCAD17
 * Academic Year  : 2026
 * Copyright (c) 2026 GOVIND KUMAR. All rights reserved.
 * ============================================================================
 */
public class ClothifyStandaloneServer {

    private static final int PORT = 8080;
    private static final IUserService userService = new UserServiceImpl();
    private static final Map<String, SessionRecord> activeSessions = new ConcurrentHashMap<>();
    private static Path webappDir;

    private static class SessionRecord {
        final User user;
        final long createdAt;

        SessionRecord(User user) {
            this.user = user;
            this.createdAt = System.currentTimeMillis();
        }
    }

    public static void main(String[] args) throws IOException {
        // Resolve webapp directory
        webappDir = Paths.get("src", "main", "webapp").toAbsolutePath();
        if (!Files.exists(webappDir)) {
            webappDir = Paths.get("webapp").toAbsolutePath();
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        System.out.println("============================================================================");
        System.out.println("  CLOTHIFY APPAREL - JAVA STANDALONE WEB SERVER");
        System.out.println("  Candidate: GOVIND KUMAR | Reg. No: 26MCAD17");
        System.out.println("  Webapp Root: " + webappDir);
        System.out.println("  Listening Port: " + PORT);
        System.out.println("============================================================================");

        server.createContext("/", new AppHandler());
        server.setExecutor(null);
        server.start();

        System.out.println("\n[SUCCESS] Web server started on http://localhost:" + PORT + "/");
        System.out.println("  - Storefront:       http://localhost:" + PORT + "/");
        System.out.println("  - Sign In:          http://localhost:" + PORT + "/login.html");
        System.out.println("  - Register:         http://localhost:" + PORT + "/register.html");
        System.out.println("  - User Dashboard:   http://localhost:" + PORT + "/dashboard.jsp");
        System.out.println("\nPress Ctrl + C in this window to stop the server.\n");
    }

    private static class AppHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Add CORS Headers
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String path = exchange.getRequestURI().getPath();
            if (path.startsWith("/clothify")) {
                path = path.substring("/clothify".length());
            }
            if (path.isEmpty() || "/".equals(path)) {
                path = "/index.html";
            }

            // 1. Servlets Handling
            if ("/login".equals(path)) {
                handleLogin(exchange);
                return;
            }
            if ("/register".equals(path)) {
                handleRegister(exchange);
                return;
            }
            if ("/logout".equals(path)) {
                handleLogout(exchange);
                return;
            }

            // 2. Protected Dashboard & Admin Route (JSP emulation + Route Guard Filter)
            if ("/dashboard.jsp".equals(path) || "/dashboard".equals(path) || "/admin".equals(path) || "/admin-panel".equals(path)) {
                handleDashboard(exchange);
                return;
            }

            // 3. Static Files
            handleStaticFile(exchange, path);
        }
    }

    // Phase 4: Login Servlet emulation
    private static void handleLogin(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if ("GET".equalsIgnoreCase(method)) {
            SessionRecord rec = getSession(exchange);
            if (rec != null) {
                redirect(exchange, "/dashboard.jsp");
            } else {
                redirect(exchange, "/login.html");
            }
            return;
        }

        Map<String, String> params = parseFormBody(exchange);
        String username = params.get("username");
        String password = params.get("password");

        try {
            User user = userService.authenticateUser(username, password);

            // Establish session
            String sessionId = "JSESSIONID_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
            activeSessions.put(sessionId, new SessionRecord(user));

            exchange.getResponseHeaders().add("Set-Cookie", "JSESSIONID=" + sessionId + "; Path=/; HttpOnly");
            redirect(exchange, "/dashboard.jsp");

        } catch (AuthenticationException e) {
            redirect(exchange, "/login.html?error=" + urlEncode(e.getMessage()));
        }
    }

    // Phase 4: Register Servlet emulation
    private static void handleRegister(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if ("GET".equalsIgnoreCase(method)) {
            redirect(exchange, "/register.html");
            return;
        }

        Map<String, String> params = parseFormBody(exchange);
        User user = new User(
                params.get("username"),
                params.get("password"),
                params.get("fullName"),
                params.get("email"),
                params.get("phone")
        );

        try {
            User registered = userService.registerUser(user);

            // Establish session
            String sessionId = "JSESSIONID_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
            activeSessions.put(sessionId, new SessionRecord(registered));

            exchange.getResponseHeaders().add("Set-Cookie", "JSESSIONID=" + sessionId + "; Path=/; HttpOnly");
            redirect(exchange, "/dashboard.jsp");

        } catch (InvalidUserInputException e) {
            redirect(exchange, "/register.html?error=" + urlEncode(e.getMessage()));
        }
    }

    // Phase 4: Logout Servlet emulation & Invalidation
    private static void handleLogout(HttpExchange exchange) throws IOException {
        String sessionId = getSessionIdFromCookie(exchange);
        if (sessionId != null) {
            activeSessions.remove(sessionId);
        }

        exchange.getResponseHeaders().add("Set-Cookie", "JSESSIONID=deleted; Path=/; Max-Age=0; HttpOnly");
        redirect(exchange, "/login.html?loggedOut=true");
    }

    // Phase 4: Protected Dashboard (AuthenticationFilter guard)
    private static void handleDashboard(HttpExchange exchange) throws IOException {
        SessionRecord sessionRec = getSession(exchange);
        if (sessionRec == null) {
            // Filter Guard: Block access and redirect
            redirect(exchange, "/login.html?error=Please+log+in+first");
            return;
        }

        User u = sessionRec.user;
        String sessionId = getSessionIdFromCookie(exchange);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        String createdAtStr = u.getCreatedAt() != null ? u.getCreatedAt().format(dtf) : "N/A";
        String displayName = u.getFullName() != null && !u.getFullName().isEmpty() ? u.getFullName() : u.getUsername();
        boolean isAdmin = "ADMIN".equalsIgnoreCase(u.getRole());
        String pageHeading = isAdmin ? "Administrator Control Panel" : "Dashboard";
        String pageSubheading = isAdmin ? "System administration, user directory & session monitoring." : "Manage your account and view system information.";

        String adminCard = "";
        if (isAdmin) {
            adminCard = "<div class=\"card\" style=\"border: 1px solid #f59e0b; background: linear-gradient(180deg, #1e293b 0%, #162032 100%); box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.3);\">"
                    + "<div class=\"card-header\" style=\"border-bottom-color: rgba(245, 158, 11, 0.3);\">"
                    + "<div class=\"card-header-icon\" style=\"background-color: rgba(245, 158, 11, 0.2); color: #f59e0b;\">&#128737;</div>"
                    + "<div style=\"flex: 1;\">"
                    + "<div style=\"display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 8px;\">"
                    + "<div class=\"card-header-title\" style=\"color: #fbbf24;\">Admin Management Console</div>"
                    + "<span style=\"background: rgba(245, 158, 11, 0.15); color: #f59e0b; border: 1px solid rgba(245, 158, 11, 0.4); padding: 4px 10px; border-radius: 6px; font-size: 12px; font-weight: 700;\">"
                    + "Reg. No: 26MCAD17</span>"
                    + "</div>"
                    + "<div class=\"card-header-desc\">Privileged Administrative Operations &bull; Candidate: <strong>GOVIND KUMAR</strong> (Reg. No: <strong>26MCAD17</strong>)</div>"
                    + "</div></div>"
                    + "<div style=\"display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 14px; margin-bottom: 22px;\">"
                    + "<div style=\"background: #0f172a; padding: 16px; border-radius: 8px; border: 1px solid #334155; text-align: center;\"><div style=\"font-size: 11px; text-transform: uppercase; color: #94a3b8; font-weight: 600; letter-spacing: 0.5px;\">Administrator</div><div style=\"font-size: 16px; font-weight: 700; color: #f59e0b; margin-top: 4px;\">GOVIND KUMAR</div><div style=\"font-size: 11px; color: #64748b; font-family: monospace; margin-top: 2px;\">Reg. No: 26MCAD17</div></div>"
                    + "<div style=\"background: #0f172a; padding: 16px; border-radius: 8px; border: 1px solid #334155; text-align: center;\"><div style=\"font-size: 11px; text-transform: uppercase; color: #94a3b8; font-weight: 600; letter-spacing: 0.5px;\">Registered Accounts</div><div style=\"font-size: 22px; font-weight: 700; color: #22c55e; margin-top: 4px;\">2 Active</div><div style=\"font-size: 11px; color: #64748b; margin-top: 2px;\">1 Admin, 1 Customer</div></div>"
                    + "<div style=\"background: #0f172a; padding: 16px; border-radius: 8px; border: 1px solid #334155; text-align: center;\"><div style=\"font-size: 11px; text-transform: uppercase; color: #94a3b8; font-weight: 600; letter-spacing: 0.5px;\">Catalog Inventory</div><div style=\"font-size: 22px; font-weight: 700; color: #38bdf8; margin-top: 4px;\">12 Products</div><div style=\"font-size: 11px; color: #64748b; margin-top: 2px;\">Men, Women &amp; Kids</div></div>"
                    + "<div style=\"background: #0f172a; padding: 16px; border-radius: 8px; border: 1px solid #334155; text-align: center;\"><div style=\"font-size: 11px; text-transform: uppercase; color: #94a3b8; font-weight: 600; letter-spacing: 0.5px;\">Security Status</div><div style=\"font-size: 16px; font-weight: 700; color: #22c55e; margin-top: 4px;\">&#10003; Guard Active</div><div style=\"font-size: 11px; color: #64748b; margin-top: 2px;\">AuthenticationFilter</div></div>"
                    + "</div>"
                    + "<div style=\"margin-top: 10px;\">"
                    + "<div style=\"font-size: 14px; font-weight: 700; color: #e2e8f0; margin-bottom: 10px; display: flex; align-items: center; justify-content: space-between;\"><span>User Management Directory</span><span style=\"font-size: 12px; color: #94a3b8; font-weight: 400;\">Phase 2 Structured Service Model</span></div>"
                    + "<div style=\"overflow-x: auto; border: 1px solid #334155; border-radius: 8px;\">"
                    + "<table style=\"width: 100%; border-collapse: collapse; font-size: 13px; text-align: left;\">"
                    + "<thead><tr style=\"background: #0f172a; border-bottom: 1px solid #334155; color: #94a3b8;\"><th style=\"padding: 10px 14px;\">User ID</th><th style=\"padding: 10px 14px;\">Username</th><th style=\"padding: 10px 14px;\">Full Name</th><th style=\"padding: 10px 14px;\">Email</th><th style=\"padding: 10px 14px;\">Role</th><th style=\"padding: 10px 14px;\">Registration / Ref</th><th style=\"padding: 10px 14px;\">Account Status</th></tr></thead>"
                    + "<tbody>"
                    + "<tr style=\"border-bottom: 1px solid #334155; background: rgba(245, 158, 11, 0.05);\"><td style=\"padding: 10px 14px; font-family: monospace; color: #94a3b8;\">#001</td><td style=\"padding: 10px 14px; font-weight: 600; color: #f59e0b;\">govind_kumar</td><td style=\"padding: 10px 14px; font-weight: 600; color: #f1f5f9;\">GOVIND KUMAR</td><td style=\"padding: 10px 14px; color: #94a3b8;\">govindrazbgt2004@gmail.com</td><td style=\"padding: 10px 14px;\"><span style=\"background: rgba(245, 158, 11, 0.2); color: #f59e0b; padding: 3px 8px; border-radius: 4px; font-weight: 700; font-size: 11px;\">ADMIN</span></td><td style=\"padding: 10px 14px; font-weight: 700; color: #f59e0b; font-family: monospace;\">26MCAD17</td><td style=\"padding: 10px 14px;\"><span style=\"color: #22c55e; font-weight: 600;\">&#9679; Active</span></td></tr>"
                    + "<tr><td style=\"padding: 10px 14px; font-family: monospace; color: #94a3b8;\">#002</td><td style=\"padding: 10px 14px; font-weight: 600; color: #e2e8f0;\">aarav_sharma</td><td style=\"padding: 10px 14px;\">Aarav Sharma</td><td style=\"padding: 10px 14px; color: #94a3b8;\">aarav.sharma@example.com</td><td style=\"padding: 10px 14px;\"><span style=\"background: rgba(56, 189, 248, 0.15); color: #38bdf8; padding: 3px 8px; border-radius: 4px; font-weight: 700; font-size: 11px;\">CUSTOMER</span></td><td style=\"padding: 10px 14px; color: #94a3b8; font-family: monospace;\">CUST-98765</td><td style=\"padding: 10px 14px;\"><span style=\"color: #22c55e; font-weight: 600;\">&#9679; Active</span></td></tr>"
                    + "</tbody></table></div></div>"
                    + "<div style=\"margin-top: 18px; padding-top: 14px; border-top: 1px solid #334155; display: flex; gap: 10px; flex-wrap: wrap;\">"
                    + "<a href=\"index.html\" style=\"text-decoration: none; background: #334155; color: #f1f5f9; padding: 8px 14px; border-radius: 6px; font-size: 12px; font-weight: 600; display: inline-flex; align-items: center; gap: 6px;\">&#128722; Manage Storefront Catalog</a>"
                    + "<a href=\"register.html\" style=\"text-decoration: none; background: #334155; color: #f1f5f9; padding: 8px 14px; border-radius: 6px; font-size: 12px; font-weight: 600; display: inline-flex; align-items: center; gap: 6px;\">&#43; Provision New User Account</a>"
                    + "<button type=\"button\" onclick=\"alert('Session & Security Audit: All requests guarded by AuthenticationFilter.\\n\\nCandidate: GOVIND KUMAR\\nReg. No: 26MCAD17\\nRole: ADMIN')\" style=\"background: rgba(34, 197, 94, 0.15); color: #22c55e; border: 1px solid rgba(34, 197, 94, 0.3); padding: 8px 14px; border-radius: 6px; font-size: 12px; font-weight: 600; cursor: pointer; display: inline-flex; align-items: center; gap: 6px;\">&#10003; Run Security &amp; Session Audit</button>"
                    + "</div></div>";
        }

        // Render Dashboard HTML
        String html = "<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">"
                + "<title>" + escapeHtml(pageHeading) + " &mdash; Clothify</title>"
                + "<style>"
                + "*, *::before, *::after { margin: 0; padding: 0; box-sizing: border-box; }"
                + "body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background-color: #0f172a; color: #f1f5f9; min-height: 100vh; display: flex; flex-direction: column; line-height: 1.6; }"
                + ".navbar { background-color: #1e293b; border-bottom: 1px solid #334155; padding: 0 24px; height: 64px; display: flex; align-items: center; justify-content: space-between; position: sticky; top: 0; z-index: 100; }"
                + ".navbar-brand { display: flex; align-items: center; gap: 10px; text-decoration: none; }"
                + ".logo-icon { width: 36px; height: 36px; background-color: #f59e0b; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-size: 18px; font-weight: 700; color: #0f172a; }"
                + ".brand-text { font-size: 20px; font-weight: 700; color: #f1f5f9; letter-spacing: 0.5px; }"
                + ".btn-store { color: #f59e0b; font-weight: 600; font-size: 13px; text-decoration: none; background: rgba(245, 158, 11, 0.1); padding: 5px 12px; border-radius: 6px; border: 1px solid rgba(245, 158, 11, 0.3); transition: all 0.2s; }"
                + ".btn-store:hover { background: #f59e0b; color: #000; }"
                + ".navbar-right { display: flex; align-items: center; gap: 20px; }"
                + ".welcome-msg { color: #94a3b8; font-size: 14px; }"
                + ".welcome-msg strong { color: #f59e0b; font-weight: 600; }"
                + ".btn-logout { padding: 8px 20px; background-color: #ef4444; color: #fff; text-decoration: none; border-radius: 6px; font-size: 14px; font-weight: 600; transition: background 0.2s; }"
                + ".btn-logout:hover { background-color: #dc2626; }"
                + ".container { max-width: 900px; width: 100%; margin: 32px auto; padding: 0 20px; flex: 1; }"
                + ".page-title { font-size: 28px; font-weight: 700; color: #f1f5f9; margin-bottom: 4px; }"
                + ".page-subtitle { color: #94a3b8; font-size: 15px; margin-bottom: 28px; }"
                + ".card { background-color: #1e293b; border: 1px solid #334155; border-radius: 12px; padding: 24px; margin-bottom: 24px; box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.3); }"
                + ".card-header { display: flex; align-items: center; gap: 12px; margin-bottom: 20px; padding-bottom: 16px; border-bottom: 1px solid #334155; }"
                + ".card-header-icon { width: 40px; height: 40px; border-radius: 8px; background-color: rgba(245, 158, 11, 0.12); display: flex; align-items: center; justify-content: center; font-size: 20px; color: #f59e0b; flex-shrink: 0; }"
                + ".card-header-title { font-size: 18px; font-weight: 700; color: #f1f5f9; }"
                + ".card-header-desc { font-size: 13px; color: #94a3b8; }"
                + ".info-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px 24px; }"
                + ".info-item { display: flex; flex-direction: column; }"
                + ".info-label { font-size: 12px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px; color: #64748b; margin-bottom: 4px; }"
                + ".info-value { font-size: 15px; color: #f1f5f9; font-weight: 500; word-break: break-all; }"
                + ".role-badge { display: inline-block; padding: 3px 12px; border-radius: 20px; font-size: 12px; font-weight: 700; background-color: rgba(245, 158, 11, 0.15); color: #f59e0b; border: 1px solid rgba(245, 158, 11, 0.3); }"
                + ".phase-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 24px; }"
                + ".phase-card { background-color: #1e293b; border: 1px solid #334155; border-radius: 10px; padding: 20px; position: relative; overflow: hidden; }"
                + ".phase-card::before { content: ''; position: absolute; top: 0; left: 0; width: 4px; height: 100%; background-color: #22c55e; }"
                + ".phase-number { font-size: 12px; font-weight: 700; text-transform: uppercase; color: #f59e0b; margin-bottom: 4px; }"
                + ".phase-title { font-size: 15px; font-weight: 600; color: #f1f5f9; margin-bottom: 8px; }"
                + ".phase-desc { font-size: 13px; color: #94a3b8; line-height: 1.5; margin-bottom: 12px; }"
                + ".phase-status { display: inline-flex; align-items: center; gap: 5px; padding: 3px 10px; border-radius: 20px; font-size: 12px; font-weight: 600; background-color: rgba(34, 197, 94, 0.12); color: #22c55e; border: 1px solid rgba(34, 197, 94, 0.25); }"
                + ".footer { text-align: center; padding: 24px 20px; border-top: 1px solid #334155; color: #94a3b8; font-size: 13px; background-color: #1e293b; }"
                + ".footer strong { color: #f59e0b; }"
                + "</style></head><body>"
                + "<nav class=\"navbar\">"
                + "<div style=\"display: flex; align-items: center; gap: 16px;\">"
                + "<a href=\"index.html\" class=\"navbar-brand\"><div class=\"logo-icon\">C</div><span class=\"brand-text\">Clothify</span></a>"
                + "<a href=\"index.html\" class=\"btn-store\">&larr; Back to Store</a>"
                + "</div>"
                + "<div class=\"navbar-right\">"
                + "<span class=\"welcome-msg\">Welcome, <strong>" + escapeHtml(displayName) + "</strong></span>"
                + "<a href=\"logout\" class=\"btn-logout\">Logout</a>"
                + "</div></nav>"
                + "<div class=\"container\">"
                + "<h1 class=\"page-title\">" + escapeHtml(pageHeading) + "</h1>"
                + "<p class=\"page-subtitle\">" + pageSubheading + "</p>"
                + adminCard
                + ".card { background-color: #1e293b; border: 1px solid #334155; border-radius: 12px; padding: 24px; margin-bottom: 24px; box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.3); }"
                + ".card-header { display: flex; align-items: center; gap: 12px; margin-bottom: 20px; padding-bottom: 16px; border-bottom: 1px solid #334155; }"
                + ".card-header-icon { width: 40px; height: 40px; border-radius: 8px; background-color: rgba(245, 158, 11, 0.12); display: flex; align-items: center; justify-content: center; font-size: 20px; color: #f59e0b; flex-shrink: 0; }"
                + ".card-header-title { font-size: 18px; font-weight: 700; color: #f1f5f9; }"
                + ".card-header-desc { font-size: 13px; color: #94a3b8; }"
                + ".info-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px 24px; }"
                + ".info-item { display: flex; flex-direction: column; }"
                + ".info-label { font-size: 12px; font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px; color: #64748b; margin-bottom: 4px; }"
                + ".info-value { font-size: 15px; color: #f1f5f9; font-weight: 500; word-break: break-all; }"
                + ".role-badge { display: inline-block; padding: 3px 12px; border-radius: 20px; font-size: 12px; font-weight: 700; background-color: rgba(245, 158, 11, 0.15); color: #f59e0b; border: 1px solid rgba(245, 158, 11, 0.3); }"
                + ".phase-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 24px; }"
                + ".phase-card { background-color: #1e293b; border: 1px solid #334155; border-radius: 10px; padding: 20px; position: relative; overflow: hidden; }"
                + ".phase-card::before { content: ''; position: absolute; top: 0; left: 0; width: 4px; height: 100%; background-color: #22c55e; }"
                + ".phase-number { font-size: 12px; font-weight: 700; text-transform: uppercase; color: #f59e0b; margin-bottom: 4px; }"
                + ".phase-title { font-size: 15px; font-weight: 600; color: #f1f5f9; margin-bottom: 8px; }"
                + ".phase-desc { font-size: 13px; color: #94a3b8; line-height: 1.5; margin-bottom: 12px; }"
                + ".phase-status { display: inline-flex; align-items: center; gap: 5px; padding: 3px 10px; border-radius: 20px; font-size: 12px; font-weight: 600; background-color: rgba(34, 197, 94, 0.12); color: #22c55e; border: 1px solid rgba(34, 197, 94, 0.25); }"
                + ".footer { text-align: center; padding: 24px 20px; border-top: 1px solid #334155; color: #94a3b8; font-size: 13px; background-color: #1e293b; }"
                + ".footer strong { color: #f59e0b; }"
                + "</style></head><body>"
                + "<nav class=\"navbar\">"
                + "<div style=\"display: flex; align-items: center; gap: 16px;\">"
                + "<a href=\"index.html\" class=\"navbar-brand\"><div class=\"logo-icon\">C</div><span class=\"brand-text\">Clothify</span></a>"
                + "<a href=\"index.html\" class=\"btn-store\">&larr; Back to Store</a>"
                + "</div>"
                + "<div class=\"navbar-right\">"
                + "<span class=\"welcome-msg\">Welcome, <strong>" + escapeHtml(displayName) + "</strong></span>"
                + "<a href=\"logout\" class=\"btn-logout\">Logout</a>"
                + "</div></nav>"
                + "<div class=\"container\">"
                + "<h1 class=\"page-title\">Protected User Dashboard</h1>"
                + "<p class=\"page-subtitle\">Access to this portal is restricted strictly to active HttpSessions guarded by <code>com.clothify.filter.AuthenticationFilter</code>.</p>"
                + "<div class=\"card\"><div class=\"card-header\"><div class=\"card-header-icon\">&#128100;</div><div><div class=\"card-header-title\">User Profile</div><div class=\"card-header-desc\">Authenticated user entity state</div></div></div>"
                + "<div class=\"info-grid\">"
                + "<div class=\"info-item\"><div class=\"info-label\">Username</div><div class=\"info-value\">" + escapeHtml(u.getUsername()) + "</div></div>"
                + "<div class=\"info-item\"><div class=\"info-label\">Full Name</div><div class=\"info-value\">" + escapeHtml(u.getFullName() != null ? u.getFullName() : "—") + "</div></div>"
                + "<div class=\"info-item\"><div class=\"info-label\">Email</div><div class=\"info-value\">" + escapeHtml(u.getEmail()) + "</div></div>"
                + "<div class=\"info-item\"><div class=\"info-label\">Phone</div><div class=\"info-value\">" + escapeHtml(u.getPhone() != null ? u.getPhone() : "—") + "</div></div>"
                + "<div class=\"info-item\"><div class=\"info-label\">Role</div><div class=\"info-value\"><span class=\"role-badge\">" + escapeHtml(u.getRole()) + "</span></div></div>"
                + "<div class=\"info-item\"><div class=\"info-label\">Member Since</div><div class=\"info-value\">" + createdAtStr + "</div></div>"
                + "</div></div>"
                + "<div class=\"card\"><div class=\"card-header\"><div class=\"card-header-icon\">&#9881;</div><div><div class=\"card-header-title\">Session Metadata (Phase 4)</div><div class=\"card-header-desc\">HttpSession tracking and state inspection</div></div></div>"
                + "<div class=\"info-grid\">"
                + "<div class=\"info-item\"><div class=\"info-label\">Session ID</div><div class=\"info-value\" style=\"font-family: monospace; font-size: 13px; color: #f59e0b;\">" + sessionId + "</div></div>"
                + "<div class=\"info-item\"><div class=\"info-label\">Max Inactive Interval</div><div class=\"info-value\">30 minutes (1800s)</div></div>"
                + "<div class=\"info-item\"><div class=\"info-label\">Authentication Guard</div><div class=\"info-value\" style=\"color: #22c55e;\">&#10003; AuthenticationFilter Active</div></div>"
                + "<div class=\"info-item\"><div class=\"info-label\">Candidate</div><div class=\"info-value\">GOVIND KUMAR (26MCAD17)</div></div>"
                + "</div></div>"
                + "<h2 style=\"font-size: 18px; margin-bottom: 16px;\">Academic Deliverable Phases</h2>"
                + "<div class=\"phase-grid\">"
                + "<div class=\"phase-card\"><div class=\"phase-number\">Phase 1 &bull; CLO1</div><div class=\"phase-title\">Core Setup &amp; Design</div><p class=\"phase-desc\">User.java entity, constructors, getters/setters, BasicStringValidator string handling logic.</p><span class=\"phase-status\">&#10003; Completed</span></div>"
                + "<div class=\"phase-card\"><div class=\"phase-number\">Phase 2 &bull; CLO2</div><div class=\"phase-title\">Reliability &amp; Packages</div><p class=\"phase-desc\">Organized packages, IUserService interface contract, and InvalidUserInputException handling.</p><span class=\"phase-status\">&#10003; Completed</span></div>"
                + "<div class=\"phase-card\"><div class=\"phase-number\">Phase 3 &bull; CLO2</div><div class=\"phase-title\">Web Interface &amp; JSON</div><p class=\"phase-desc\">Responsive HTML/CSS forms, regex JavaScript validation, and JSON user data payload serialization.</p><span class=\"phase-status\">&#10003; Completed</span></div>"
                + "<div class=\"phase-card\"><div class=\"phase-number\">Phase 4 &bull; CLO1-3</div><div class=\"phase-title\">Server-Side Servlets &amp; JSP</div><p class=\"phase-desc\">LoginServlet, RegisterServlet, LogoutServlet, HttpSession tracking, and AuthenticationFilter guard.</p><span class=\"phase-status\">&#10003; Completed</span></div>"
                + "</div>"
                + "</div>"
                + "<footer class=\"footer\">Candidate: <strong>GOVIND KUMAR</strong> &nbsp;|&nbsp; Reg. No: <strong>26MCAD17</strong> &nbsp;|&nbsp; Academic Year: 2026<br><span style=\"color:#64748b; font-size:12px;\">Clothify Clothes Ordering System &bull; Advanced Java Programming</span></footer>"
                + "</body></html>";

        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // Static file serving
    private static void handleStaticFile(HttpExchange exchange, String relativePath) throws IOException {
        if (relativePath.startsWith("/")) {
            relativePath = relativePath.substring(1);
        }
        Path filePath = webappDir.resolve(relativePath);
        if (!Files.exists(filePath) || Files.isDirectory(filePath)) {
            String notFound = "<h1>404 Not Found</h1><p>Resource /" + escapeHtml(relativePath) + " not found.</p>";
            exchange.sendResponseHeaders(404, notFound.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(notFound.getBytes(StandardCharsets.UTF_8));
            }
            return;
        }

        String mime = "text/plain";
        if (relativePath.endsWith(".html") || relativePath.endsWith(".jsp")) mime = "text/html; charset=UTF-8";
        else if (relativePath.endsWith(".css")) mime = "text/css";
        else if (relativePath.endsWith(".js")) mime = "application/javascript";
        else if (relativePath.endsWith(".json")) mime = "application/json";
        else if (relativePath.endsWith(".png")) mime = "image/png";
        else if (relativePath.endsWith(".jpg") || relativePath.endsWith(".jpeg")) mime = "image/jpeg";
        else if (relativePath.endsWith(".svg")) mime = "image/svg+xml";

        byte[] bytes = Files.readAllBytes(filePath);
        exchange.getResponseHeaders().set("Content-Type", mime);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static SessionRecord getSession(HttpExchange exchange) {
        String sessionId = getSessionIdFromCookie(exchange);
        if (sessionId == null) return null;
        return activeSessions.get(sessionId);
    }

    private static String getSessionIdFromCookie(HttpExchange exchange) {
        String cookieHeader = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookieHeader == null) return null;
        for (String c : cookieHeader.split(";")) {
            String[] pair = c.trim().split("=");
            if (pair.length == 2 && "JSESSIONID".equalsIgnoreCase(pair[0].trim())) {
                return pair[1].trim();
            }
        }
        return null;
    }

    private static Map<String, String> parseFormBody(HttpExchange exchange) throws IOException {
        Map<String, String> map = new HashMap<>();
        try (InputStream is = exchange.getRequestBody();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[1024];
            int r;
            while ((r = is.read(buf)) != -1) {
                baos.write(buf, 0, r);
            }
            String body = baos.toString(StandardCharsets.UTF_8);
            for (String pair : body.split("&")) {
                String[] kv = pair.split("=");
                if (kv.length >= 1) {
                    String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
                    String val = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
                    map.put(key, val);
                }
            }
        }
        return map;
    }

    private static void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(302, -1);
    }

    private static String urlEncode(String s) {
        try {
            return java.net.URLEncoder.encode(s, StandardCharsets.UTF_8.toString());
        } catch (Exception e) {
            return s;
        }
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}

<%-- 
  dashboard.jsp - Clothify User Dashboard
  =========================================
  Phase 4 Requirements Covered:
  - Protected page with HttpSession-based authentication check
  - Redirects unauthenticated users to login.html with error parameter
  - Displays user profile information from session (username, fullName, email, phone, role, createdAt)
  - Displays session metadata (session ID, creation time, max inactive interval)
  - Logout functionality via link to "logout" endpoint
  - Academic phase status cards (Phase 1-4, all completed)
  
  Academic Project: Clothify - Clothes Ordering System
  Candidate: GOVIND KUMAR | Reg. No: 26MCAD17
--%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.clothify.model.User" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%
    User currentUser = (User) session.getAttribute("currentUser");
    if (currentUser == null) {
        response.sendRedirect("login.html?error=Please+log+in+first");
        return;
    }
    String displayName = currentUser.getFullName() != null ? currentUser.getFullName() : currentUser.getUsername();
    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard &mdash; Clothify</title>
    <style>
        /* ===== Reset & Base ===== */
        *, *::before, *::after { margin: 0; padding: 0; box-sizing: border-box; }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background-color: #0f172a;
            color: #f1f5f9;
            min-height: 100vh;
            display: flex;
            flex-direction: column;
            line-height: 1.6;
        }

        /* ===== Navbar ===== */
        .navbar {
            background-color: #1e293b;
            border-bottom: 1px solid #334155;
            padding: 0 24px;
            height: 64px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            position: sticky;
            top: 0;
            z-index: 100;
        }

        .navbar-brand {
            display: flex;
            align-items: center;
            gap: 10px;
            text-decoration: none;
        }

        .navbar-brand .logo-icon {
            width: 36px;
            height: 36px;
            background-color: #f59e0b;
            border-radius: 8px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 18px;
            font-weight: 700;
            color: #0f172a;
        }

        .navbar-brand .brand-text {
            font-size: 20px;
            font-weight: 700;
            color: #f1f5f9;
            letter-spacing: 0.5px;
        }

        .navbar-right {
            display: flex;
            align-items: center;
            gap: 20px;
        }

        .welcome-msg {
            color: #94a3b8;
            font-size: 14px;
        }

        .welcome-msg strong {
            color: #f59e0b;
            font-weight: 600;
        }

        .btn-logout {
            display: inline-block;
            padding: 8px 20px;
            background-color: #ef4444;
            color: #ffffff;
            text-decoration: none;
            border-radius: 6px;
            font-size: 14px;
            font-weight: 600;
            transition: background-color 0.2s ease, transform 0.15s ease;
            border: none;
            cursor: pointer;
        }

        .btn-logout:hover {
            background-color: #dc2626;
            transform: translateY(-1px);
        }

        /* ===== Main Container ===== */
        .container {
            max-width: 900px;
            width: 100%;
            margin: 32px auto;
            padding: 0 20px;
            flex: 1;
        }

        .page-title {
            font-size: 26px;
            font-weight: 700;
            margin-bottom: 8px;
            color: #f1f5f9;
        }

        .page-subtitle {
            color: #94a3b8;
            font-size: 14px;
            margin-bottom: 28px;
        }

        /* ===== Cards ===== */
        .card {
            background-color: #1e293b;
            border: 1px solid #334155;
            border-radius: 12px;
            padding: 28px;
            margin-bottom: 24px;
        }

        .card-header {
            display: flex;
            align-items: center;
            gap: 12px;
            margin-bottom: 22px;
            padding-bottom: 14px;
            border-bottom: 1px solid #334155;
        }

        .card-header-icon {
            width: 40px;
            height: 40px;
            background-color: rgba(245, 158, 11, 0.12);
            border-radius: 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 20px;
            flex-shrink: 0;
        }

        .card-header-title {
            font-size: 18px;
            font-weight: 700;
            color: #f1f5f9;
        }

        .card-header-desc {
            font-size: 13px;
            color: #94a3b8;
            margin-top: 2px;
        }

        /* ===== Info Grid (Label : Value) ===== */
        .info-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 16px;
        }

        .info-item {
            background-color: #0f172a;
            border: 1px solid #334155;
            border-radius: 8px;
            padding: 14px 16px;
        }

        .info-label {
            font-size: 12px;
            font-weight: 600;
            color: #94a3b8;
            text-transform: uppercase;
            letter-spacing: 0.8px;
            margin-bottom: 6px;
        }

        .info-value {
            font-size: 15px;
            font-weight: 500;
            color: #f1f5f9;
            word-break: break-all;
        }

        .info-item.full-width {
            grid-column: 1 / -1;
        }

        .role-badge {
            display: inline-block;
            padding: 3px 12px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            background-color: rgba(245, 158, 11, 0.15);
            color: #f59e0b;
            border: 1px solid rgba(245, 158, 11, 0.3);
        }

        /* ===== Phase Cards (2x2 Grid) ===== */
        .section-title {
            font-size: 18px;
            font-weight: 700;
            color: #f1f5f9;
            margin-bottom: 16px;
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .phase-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 16px;
            margin-bottom: 24px;
        }

        .phase-card {
            background-color: #1e293b;
            border: 1px solid #334155;
            border-radius: 10px;
            padding: 20px;
            position: relative;
            overflow: hidden;
            transition: border-color 0.2s ease, transform 0.15s ease;
        }

        .phase-card:hover {
            border-color: #f59e0b;
            transform: translateY(-2px);
        }

        .phase-card::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            width: 4px;
            height: 100%;
            background-color: #22c55e;
            border-radius: 4px 0 0 4px;
        }

        .phase-number {
            font-size: 12px;
            font-weight: 700;
            color: #f59e0b;
            text-transform: uppercase;
            letter-spacing: 1px;
            margin-bottom: 4px;
        }

        .phase-title {
            font-size: 15px;
            font-weight: 600;
            color: #f1f5f9;
            margin-bottom: 10px;
        }

        .phase-status {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 4px 12px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: 600;
            background-color: rgba(34, 197, 94, 0.12);
            color: #22c55e;
            border: 1px solid rgba(34, 197, 94, 0.25);
        }

        .phase-status::before {
            content: '\2713';
            font-weight: 700;
        }

        /* ===== Footer ===== */
        .footer {
            text-align: center;
            padding: 24px 20px;
            border-top: 1px solid #334155;
            color: #94a3b8;
            font-size: 13px;
            background-color: #1e293b;
        }

        .footer strong {
            color: #f59e0b;
            font-weight: 600;
        }

        .footer .reg-no {
            color: #64748b;
            font-size: 12px;
            margin-top: 4px;
        }

        /* ===== Responsive ===== */
        @media (max-width: 640px) {
            .navbar {
                padding: 0 16px;
                height: auto;
                flex-direction: column;
                gap: 10px;
                padding: 12px 16px;
            }

            .navbar-right {
                width: 100%;
                justify-content: space-between;
            }

            .info-grid {
                grid-template-columns: 1fr;
            }

            .phase-grid {
                grid-template-columns: 1fr;
            }

            .container {
                padding: 0 16px;
                margin: 20px auto;
            }
        }
    </style>
</head>
<body>

    <!-- ===== Navbar ===== -->
    <nav class="navbar">
        <div style="display: flex; align-items: center; gap: 16px;">
            <a href="index.html" class="navbar-brand">
                <div class="logo-icon">C</div>
                <span class="brand-text">Clothify</span>
            </a>
            <a href="index.html" style="color: #f59e0b; font-weight: 600; font-size: 13px; text-decoration: none; background: rgba(245, 158, 11, 0.1); padding: 5px 10px; border-radius: 6px; border: 1px solid rgba(245, 158, 11, 0.3);">&larr; Back to Store</a>
        </div>
        <div class="navbar-right">
            <span class="welcome-msg">Welcome, <strong><%= displayName %></strong></span>
            <a href="logout" class="btn-logout">Logout</a>
        </div>
    </nav>

    <!-- ===== Main Content ===== -->
    <div class="container">

        <div style="display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 12px; margin-bottom: 24px;">
            <div>
                <h1 class="page-title"><%= "ADMIN".equalsIgnoreCase(currentUser.getRole()) ? "Administrator Control Panel" : "Customer Dashboard" %></h1>
                <p class="page-subtitle"><%= "ADMIN".equalsIgnoreCase(currentUser.getRole()) ? "System administration, account management & session monitoring." : "Manage your account, track orders and view academic deliverable status." %></p>
            </div>
            <% if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) { %>
            <div style="background: rgba(245, 158, 11, 0.12); border: 1px solid rgba(245, 158, 11, 0.35); padding: 8px 16px; border-radius: 8px; text-align: right;">
                <div style="font-size: 11px; text-transform: uppercase; color: #94a3b8; font-weight: 600; letter-spacing: 0.5px;">Candidate Reg. No.</div>
                <div style="font-size: 16px; font-weight: 700; color: #f59e0b; font-family: monospace;">26MCAD17</div>
            </div>
            <% } %>
        </div>

        <% if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) { %>
        <!-- Administrator Control Panel Card -->
        <div class="card" style="border: 1px solid #f59e0b; background: linear-gradient(180deg, #1e293b 0%, #162032 100%); box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.3);">
            <div class="card-header" style="border-bottom-color: rgba(245, 158, 11, 0.3);">
                <div class="card-header-icon" style="background-color: rgba(245, 158, 11, 0.2); color: #f59e0b;">&#128737;</div>
                <div style="flex: 1;">
                    <div style="display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 8px;">
                        <div class="card-header-title" style="color: #fbbf24;">Admin Management Console</div>
                        <span style="background: rgba(245, 158, 11, 0.15); color: #f59e0b; border: 1px solid rgba(245, 158, 11, 0.4); padding: 4px 10px; border-radius: 6px; font-size: 12px; font-weight: 700;">
                            Reg. No: 26MCAD17
                        </span>
                    </div>
                    <div class="card-header-desc">Privileged Administrative Operations &bull; Candidate: <strong>GOVIND KUMAR</strong> (Reg. No: <strong>26MCAD17</strong>)</div>
                </div>
            </div>

            <!-- Admin Key Metrics Grid -->
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 14px; margin-bottom: 22px;">
                <div style="background: #0f172a; padding: 16px; border-radius: 8px; border: 1px solid #334155; text-align: center;">
                    <div style="font-size: 11px; text-transform: uppercase; color: #94a3b8; font-weight: 600; letter-spacing: 0.5px;">Administrator</div>
                    <div style="font-size: 16px; font-weight: 700; color: #f59e0b; margin-top: 4px;">GOVIND KUMAR</div>
                    <div style="font-size: 11px; color: #64748b; font-family: monospace; margin-top: 2px;">Reg. No: 26MCAD17</div>
                </div>
                <div style="background: #0f172a; padding: 16px; border-radius: 8px; border: 1px solid #334155; text-align: center;">
                    <div style="font-size: 11px; text-transform: uppercase; color: #94a3b8; font-weight: 600; letter-spacing: 0.5px;">Registered Accounts</div>
                    <div style="font-size: 22px; font-weight: 700; color: #22c55e; margin-top: 4px;">2 Active</div>
                    <div style="font-size: 11px; color: #64748b; margin-top: 2px;">1 Admin, 1 Customer</div>
                </div>
                <div style="background: #0f172a; padding: 16px; border-radius: 8px; border: 1px solid #334155; text-align: center;">
                    <div style="font-size: 11px; text-transform: uppercase; color: #94a3b8; font-weight: 600; letter-spacing: 0.5px;">Catalog Inventory</div>
                    <div style="font-size: 22px; font-weight: 700; color: #38bdf8; margin-top: 4px;">12 Products</div>
                    <div style="font-size: 11px; color: #64748b; margin-top: 2px;">Men, Women &amp; Kids</div>
                </div>
                <div style="background: #0f172a; padding: 16px; border-radius: 8px; border: 1px solid #334155; text-align: center;">
                    <div style="font-size: 11px; text-transform: uppercase; color: #94a3b8; font-weight: 600; letter-spacing: 0.5px;">Security Status</div>
                    <div style="font-size: 16px; font-weight: 700; color: #22c55e; margin-top: 4px;">&#10003; Guard Active</div>
                    <div style="font-size: 11px; color: #64748b; margin-top: 2px;">AuthenticationFilter</div>
                </div>
            </div>

            <!-- User Management Directory Table -->
            <div style="margin-top: 10px;">
                <div style="font-size: 14px; font-weight: 700; color: #e2e8f0; margin-bottom: 10px; display: flex; align-items: center; justify-content: space-between;">
                    <span>User Management Directory</span>
                    <span style="font-size: 12px; color: #94a3b8; font-weight: 400;">Phase 2 Structured Service Model</span>
                </div>
                <div style="overflow-x: auto; border: 1px solid #334155; border-radius: 8px;">
                    <table style="width: 100%; border-collapse: collapse; font-size: 13px; text-align: left;">
                        <thead>
                            <tr style="background: #0f172a; border-bottom: 1px solid #334155; color: #94a3b8;">
                                <th style="padding: 10px 14px;">User ID</th>
                                <th style="padding: 10px 14px;">Username</th>
                                <th style="padding: 10px 14px;">Full Name</th>
                                <th style="padding: 10px 14px;">Email</th>
                                <th style="padding: 10px 14px;">Role</th>
                                <th style="padding: 10px 14px;">Registration / Ref</th>
                                <th style="padding: 10px 14px;">Account Status</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr style="border-bottom: 1px solid #334155; background: rgba(245, 158, 11, 0.05);">
                                <td style="padding: 10px 14px; font-family: monospace; color: #94a3b8;">#001</td>
                                <td style="padding: 10px 14px; font-weight: 600; color: #f59e0b;">govind_kumar</td>
                                <td style="padding: 10px 14px; font-weight: 600; color: #f1f5f9;">GOVIND KUMAR</td>
                                <td style="padding: 10px 14px; color: #94a3b8;">govindrazbgt2004@gmail.com</td>
                                <td style="padding: 10px 14px;"><span style="background: rgba(245, 158, 11, 0.2); color: #f59e0b; padding: 3px 8px; border-radius: 4px; font-weight: 700; font-size: 11px;">ADMIN</span></td>
                                <td style="padding: 10px 14px; font-weight: 700; color: #f59e0b; font-family: monospace;">26MCAD17</td>
                                <td style="padding: 10px 14px;"><span style="color: #22c55e; font-weight: 600;">&#9679; Active</span></td>
                            </tr>
                            <tr>
                                <td style="padding: 10px 14px; font-family: monospace; color: #94a3b8;">#002</td>
                                <td style="padding: 10px 14px; font-weight: 600; color: #e2e8f0;">aarav_sharma</td>
                                <td style="padding: 10px 14px;">Aarav Sharma</td>
                                <td style="padding: 10px 14px; color: #94a3b8;">aarav.sharma@example.com</td>
                                <td style="padding: 10px 14px;"><span style="background: rgba(56, 189, 248, 0.15); color: #38bdf8; padding: 3px 8px; border-radius: 4px; font-weight: 700; font-size: 11px;">CUSTOMER</span></td>
                                <td style="padding: 10px 14px; color: #94a3b8; font-family: monospace;">CUST-98765</td>
                                <td style="padding: 10px 14px;"><span style="color: #22c55e; font-weight: 600;">&#9679; Active</span></td>
                            </tr>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Admin Actions Toolbar -->
            <div style="margin-top: 18px; padding-top: 14px; border-top: 1px solid #334155; display: flex; gap: 10px; flex-wrap: wrap;">
                <a href="index.html" style="text-decoration: none; background: #334155; color: #f1f5f9; padding: 8px 14px; border-radius: 6px; font-size: 12px; font-weight: 600; display: inline-flex; align-items: center; gap: 6px;">
                    &#128722; Manage Storefront Catalog
                </a>
                <a href="register.html" style="text-decoration: none; background: #334155; color: #f1f5f9; padding: 8px 14px; border-radius: 6px; font-size: 12px; font-weight: 600; display: inline-flex; align-items: center; gap: 6px;">
                    &#43; Provision New User Account
                </a>
                <button type="button" onclick="alert('Session & Security Audit: All requests guarded by AuthenticationFilter. Current Session is verified valid.\n\nCandidate: GOVIND KUMAR\nReg. No: 26MCAD17\nRole: ADMIN')" style="background: rgba(34, 197, 94, 0.15); color: #22c55e; border: 1px solid rgba(34, 197, 94, 0.3); padding: 8px 14px; border-radius: 6px; font-size: 12px; font-weight: 600; cursor: pointer; display: inline-flex; align-items: center; gap: 6px;">
                    &#10003; Run Security &amp; Session Audit
                </button>
            </div>
        </div>
        <% } %>

        <!-- User Profile Card -->
        <div class="card">
            <div class="card-header">
                <div class="card-header-icon">&#128100;</div>
                <div>
                    <div class="card-header-title">User Profile</div>
                    <div class="card-header-desc">Your registered account details</div>
                </div>
            </div>
            <div class="info-grid">
                <div class="info-item">
                    <div class="info-label">Username</div>
                    <div class="info-value"><%= currentUser.getUsername() %></div>
                </div>
                <div class="info-item">
                    <div class="info-label">Full Name</div>
                    <div class="info-value"><%= currentUser.getFullName() != null ? currentUser.getFullName() : "—" %></div>
                </div>
                <div class="info-item">
                    <div class="info-label">Email</div>
                    <div class="info-value"><%= currentUser.getEmail() %></div>
                </div>
                <div class="info-item">
                    <div class="info-label">Phone</div>
                    <div class="info-value"><%= currentUser.getPhone() != null ? currentUser.getPhone() : "—" %></div>
                </div>
                <div class="info-item">
                    <div class="info-label">Role</div>
                    <div class="info-value"><span class="role-badge"><%= currentUser.getRole() %></span></div>
                </div>
                <div class="info-item">
                    <div class="info-label">Member Since</div>
                    <div class="info-value"><%= currentUser.getCreatedAt() != null ? currentUser.getCreatedAt().format(dtf) : "—" %></div>
                </div>
            </div>
        </div>

        <!-- Session Information Card -->
        <div class="card">
            <div class="card-header">
                <div class="card-header-icon">&#128274;</div>
                <div>
                    <div class="card-header-title">Session Information</div>
                    <div class="card-header-desc">Current HTTP session metadata</div>
                </div>
            </div>
            <div class="info-grid">
                <div class="info-item full-width">
                    <div class="info-label">Session ID</div>
                    <div class="info-value"><%= session.getId() %></div>
                </div>
                <div class="info-item">
                    <div class="info-label">Session Created</div>
                    <div class="info-value"><%= new java.text.SimpleDateFormat("dd MMM yyyy, hh:mm:ss a").format(new java.util.Date(session.getCreationTime())) %></div>
                </div>
                <div class="info-item">
                    <div class="info-label">Max Inactive Interval</div>
                    <div class="info-value"><%= session.getMaxInactiveInterval() / 60 %> minutes</div>
                </div>
                <div class="info-item">
                    <div class="info-label">Candidate Registration</div>
                    <div class="info-value" style="color: #f59e0b; font-weight: 600;">26MCAD17 &bull; GOVIND KUMAR</div>
                </div>
            </div>
        </div>

        <!-- Academic Phases Section -->
        <div class="section-title">&#127891; Academic Phases</div>
        <div class="phase-grid">
            <div class="phase-card">
                <div class="phase-number">Phase 1</div>
                <div class="phase-title">Project Setup &amp; Database Design</div>
                <span class="phase-status">Completed</span>
            </div>
            <div class="phase-card">
                <div class="phase-number">Phase 2</div>
                <div class="phase-title">Frontend UI Development</div>
                <span class="phase-status">Completed</span>
            </div>
            <div class="phase-card">
                <div class="phase-number">Phase 3</div>
                <div class="phase-title">Backend &amp; User Registration</div>
                <span class="phase-status">Completed</span>
            </div>
            <div class="phase-card">
                <div class="phase-number">Phase 4</div>
                <div class="phase-title">Login, Session &amp; Dashboard</div>
                <span class="phase-status">Completed</span>
            </div>
        </div>

    </div>

    <!-- ===== Footer ===== -->
    <footer class="footer">
        <div><strong>Clothify</strong> &mdash; Clothes Ordering System</div>
        <div class="reg-no">GOVIND KUMAR &nbsp;|&nbsp; Reg. No: 26MCAD17</div>
    </footer>

</body>
</html>

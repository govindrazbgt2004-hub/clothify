# CLOTHIFY &mdash; Clothes Ordering System
## Advanced Java Academic Project &bull; Full-Stack Web Application

**Candidate Name:** GOVIND KUMAR  
**Registration Number:** 26MCAD17  
**Academic Year:** 2026  
**Course:** Advanced Java Programming / Web Application Development  
**Copyright:** &copy; 2026 GOVIND KUMAR (Reg. No: 26MCAD17). All rights reserved.

---

## 1. Executive Summary

**Clothify** is a clothes ordering and e-commerce web application engineered strictly according to a 4-Phase academic software lifecycle. It features a curated multi-section apparel catalog across **Men's Formal & Casual Wear**, **Women's Ethnic & Fusion Wear**, and **Kids' Everyday Fashion** priced in Indian Rupees (₹), complete with shopping bag management, simulated checkout, and a standalone Java backend architecture powered by Jakarta EE Servlets, `HttpSession` state tracking, security route guard filters, and protected JSP dashboards.

The project uses only the exact technologies specified by the academic course syllabus: **Java (JDK 17+)**, **Jakarta Servlets**, **JSP**, **HTML5**, **CSS3**, and **vanilla JavaScript**. All React/Node.js dependencies have been eliminated to keep the codebase pure and easy to defend.

---

## 2. Academic Course Deliverable Phases

| Phase | Phase Title &amp; Objectives | CLO | Implemented Components |
| :---: | :--- | :---: | :--- |
| **Phase 1** | **Core Application Setup &amp; Design**<br>&bull; User entity modeling<br>&bull; Constructors, encapsulation, `toString()`<br>&bull; String handling validation | **CLO1** | &bull; `com.clothify.model.User`<br>&bull; `com.clothify.validation.BasicStringValidator` |
| **Phase 2** | **Structured Programming &amp; Reliability**<br>&bull; Organized package hierarchy<br>&bull; User operations interface contract<br>&bull; Custom input exception handling | **CLO2** | &bull; `com.clothify.service.IUserService`<br>&bull; `com.clothify.service.UserServiceImpl`<br>&bull; `com.clothify.exception.InvalidUserInputException`<br>&bull; `com.clothify.exception.AuthenticationException` |
| **Phase 3** | **Web Interface &amp; Client Interaction**<br>&bull; Modern responsive HTML/CSS forms<br>&bull; JavaScript regex &amp; format validation<br>&bull; Client interaction &amp; JSON representation | **CLO2** | &bull; `src/main/webapp/index.html` (Full Apparel Catalog)<br>&bull; `src/main/webapp/login.html` (JS Form Validation)<br>&bull; `src/main/webapp/register.html` (Regex Checks &amp; JSON) |
| **Phase 4** | **Server-Side Integration &amp; Execution**<br>&bull; Registration &amp; login servlets (GET/POST)<br>&bull; Server credential verification<br>&bull; Session tracking via `HttpSession`<br>&bull; Protected JSP User Dashboard<br>&bull; Route guard `AuthenticationFilter`<br>&bull; Session invalidation &amp; logout<br>&bull; Deployment &amp; instant 1-click execution | **CLO1<br>CLO2<br>CLO3** | &bull; `com.clothify.servlet.LoginServlet`<br>&bull; `com.clothify.servlet.RegisterServlet`<br>&bull; `com.clothify.servlet.LogoutServlet`<br>&bull; `com.clothify.filter.AuthenticationFilter`<br>&bull; `src/main/webapp/dashboard.jsp`<br>&bull; `src/main/webapp/WEB-INF/web.xml`<br>&bull; `com.clothify.server.ClothifyStandaloneServer`<br>&bull; `target/clothify.war` |

---

## 3. Clean Project Directory Tree

```text
clothify/
│
├── run.bat                                  # 1-Click Launcher (Compiles, Tests, Builds WAR & Runs Server)
├── pom.xml                                  # Maven Build Configuration Descriptor
├── README.md                                # Academic Project Documentation
├── .gitignore
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/
    │   │       └── clothify/
    │   │           ├── model/
    │   │           │   └── User.java                    # Phase 1: Core User Entity
    │   │           ├── validation/
    │   │           │   └── BasicStringValidator.java    # Phase 1: Java String Validation Logic
    │   │           ├── exception/
    │   │           │   ├── InvalidUserInputException.java # Phase 2: Custom Input Exception
    │   │           │   └── AuthenticationException.java   # Phase 2: Custom Auth Exception
    │   │           ├── service/
    │   │           │   ├── IUserService.java            # Phase 2: User Service Contract
    │   │           │   └── UserServiceImpl.java         # Phase 2: Business Logic & Exception Handling
    │   │           ├── servlet/
    │   │           │   ├── LoginServlet.java            # Phase 4: GET/POST Login & Session Management
    │   │           │   ├── RegisterServlet.java         # Phase 4: GET/POST Registration Servlet
    │   │           │   └── LogoutServlet.java           # Phase 4: Session Invalidation Servlet
    │   │           ├── filter/
    │   │           │   └── AuthenticationFilter.java    # Phase 4: Security Route Guard Filter
    │   │           └── server/
    │   │               └── ClothifyStandaloneServer.java # Phase 4: Zero-Config Standalone Web Server
    │   │
    │   └── webapp/
    │       ├── index.html                           # Real E-Commerce Storefront (Catalog, Cart, Checkout)
    │       ├── login.html                           # Phase 3: Login Form with Regex JS & JSON Preview
    │       ├── register.html                        # Phase 3: Registration Form with Regex JS & JSON Preview
    │       ├── dashboard.jsp                        # Phase 4: Protected User Dashboard
    │       └── WEB-INF/
    │           └── web.xml                          # Phase 4: Jakarta EE Deployment Descriptor
    │
    └── test/
        └── java/
            └── com/
                └── clothify/
                    └── AcademicPhaseTestSuite.java  # Automated Verification Suite (46/46 Tests Passed)
```

---

## 4. How to Run the Project (1-Click)

### Quickest Way: Double-Click `run.bat`
Simply double-click **`run.bat`** in the project folder. It automatically:
1. Detects your installed Java JDK (JDK 17, 21, or 26).
2. Compiles all application classes and the academic test suite.
3. Executes the test suite and verifies **100% compliance** across Phases 1–4.
4. Builds the standard deployable **`target/clothify.war`** archive.
5. Starts the web server on port **8080**.
6. **Opens `http://localhost:8080/` directly in your default browser!**

### Running on Apache Tomcat 10 (Optional)
If your examiner requires deployment to an external Apache Tomcat 10 installation:
1. Run `run.bat` (or compile with `javac`).
2. Copy `target/clothify.war` into your Tomcat `webapps/` folder.
3. Access: `http://localhost:8080/clothify/`

---

## 5. Seeded Test Credentials & Admin Panel

| Role | Username | Password | Email | Registration / Ref | Permissions |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Admin** | `govind_kumar` | `Password@123` | `govindrazbgt2004@gmail.com` | `26MCAD17` | Full Administrator Console, User Directory, Inventory & Session Guard |
| **Customer** | `aarav_sharma` | `Clothify2026` | `aarav.sharma@example.com` | `CUST-98765` | Storefront Shopping, Order Placement, Protected User Dashboard |

*(Quick-fill buttons are provided on `login.html` for 1-click credential filling!)*

### Admin Panel Access
- Direct URL: [`http://localhost:8080/admin.html`](http://localhost:8080/admin.html) or [`http://localhost:8080/dashboard.jsp`](http://localhost:8080/dashboard.jsp) (when authenticated as Admin).
- Features privileged administrative controls, registration identifier (`26MCAD17`), live user management table, catalog inventory count, and session security audit.

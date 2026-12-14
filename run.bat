@echo off
REM ============================================================================
REM Clothify Clothes Ordering System - Instant 1-Click Runner
REM Candidate: GOVIND KUMAR (Reg. No: 26MCAD17)
REM Academic Year: 2026 | Course: Advanced Java Programming
REM Copyright (c) 2026 GOVIND KUMAR. All rights reserved.
REM ============================================================================

title Clothify Clothes Ordering System - Govind Kumar (26MCAD17)
color 0E

echo.
echo ============================================================================
echo   CLOTHIFY APPAREL - 1-CLICK INSTANT LAUNCHER
echo   Candidate: GOVIND KUMAR ^| Reg. No: 26MCAD17
echo   Copyright (c) 2026 GOVIND KUMAR. All rights reserved.
echo ============================================================================
echo.

cd /d "%~dp0"

REM 1. Detect Java JDK
set "JAVAC_BIN=javac"
set "JAVA_BIN=java"
set "JAR_BIN=jar"

where java >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    if exist "C:\Program Files\Java\jdk-26.0.2.1\bin\java.exe" (
        set "JAVA_BIN=C:\Program Files\Java\jdk-26.0.2.1\bin\java.exe"
        set "JAVAC_BIN=C:\Program Files\Java\jdk-26.0.2.1\bin\javac.exe"
        set "JAR_BIN=C:\Program Files\Java\jdk-26.0.2.1\bin\jar.exe"
    ) else if exist "C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\java.exe" (
        set "JAVA_BIN=C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\java.exe"
        set "JAVAC_BIN=C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\javac.exe"
        set "JAR_BIN=C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin\jar.exe"
    ) else (
        echo [ERROR] Java JDK is not detected on your system!
        echo Please install JDK 17+ from https://adoptium.net/
        pause
        exit /b 1
    )
)

echo [*] Checking Java version...
"%JAVA_BIN%" -version
echo.

REM 2. Determine Classpath
set "SERVLET_JAR=.m2\jakarta\servlet\jakarta.servlet-api\6.0.0\jakarta.servlet-api-6.0.0.jar"
if not exist "%SERVLET_JAR%" (
    set "SERVLET_JAR=%USERPROFILE%\.m2\repository\jakarta\servlet\jakarta.servlet-api\6.0.0\jakarta.servlet-api-6.0.0.jar"
)
set "CP=target\classes;%SERVLET_JAR%"

REM 3. Compile Java Sources
echo [*] Compiling Java Application Sources (Phases 1, 2, 4)...
if not exist "target\classes" mkdir target\classes
if not exist "target\test-classes" mkdir target\test-classes

"%JAVAC_BIN%" --release 17 -cp "%CP%" -d target\classes src\main\java\com\clothify\model\*.java src\main\java\com\clothify\validation\*.java src\main\java\com\clothify\exception\*.java src\main\java\com\clothify\service\*.java src\main\java\com\clothify\servlet\*.java src\main\java\com\clothify\filter\*.java src\main\java\com\clothify\server\*.java
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Java compilation failed!
    pause
    exit /b 1
)
echo [OK] Compiled main classes successfully.

echo [*] Compiling Academic Phase Test Suite...
"%JAVAC_BIN%" --release 17 -cp "%CP%;target\classes" -d target\test-classes src\test\java\com\clothify\AcademicPhaseTestSuite.java
if %ERRORLEVEL% NEQ 0 (
    echo [WARNING] Test suite compilation encountered an issue.
)

echo.
REM 4. Run Academic Test Suite
echo [*] Executing Academic Verification Test Suite (Phases 1 - 4)...
echo.
"%JAVA_BIN%" -cp "target\test-classes;target\classes;%CP%" com.clothify.AcademicPhaseTestSuite
echo.

REM 5. Build clothify.war for Tomcat 10 Deployment
echo [*] Packaging deployable clothify.war Archive...
set "STAGING=target\war-staging"
if exist "%STAGING%" rmdir /s /q "%STAGING%"
mkdir "%STAGING%\WEB-INF\classes"

xcopy /s /e /y /q src\main\webapp\* "%STAGING%\" >nul
xcopy /s /e /y /q target\classes\* "%STAGING%\WEB-INF\classes\" >nul

where "%JAR_BIN%" >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    "%JAR_BIN%" -cvf target\clothify.war -C "%STAGING%" . >nul
    echo [SUCCESS] Built deployable target\clothify.war!
)

echo.
echo ============================================================================
echo   STARTING CLOTHIFY JAVA STANDALONE WEB SERVER (PORT 8080)
echo ============================================================================
echo   - Storefront Catalog:  http://localhost:8080/
echo   - Admin Panel Console: http://localhost:8080/admin.html
echo   - Sign In (Servlets):  http://localhost:8080/login.html
echo   - Register Form:       http://localhost:8080/register.html
echo   - User Dashboard:      http://localhost:8080/dashboard.jsp
echo.
echo   Opening Storefront in your browser...
echo   Press Ctrl + C in this terminal to stop the server.
echo ============================================================================
echo.

REM Automatically launch default browser
timeout /t 2 /nobreak >nul
start "" http://localhost:8080/

REM Start the server (blocks until user presses Ctrl+C)
"%JAVA_BIN%" -cp "target\classes;%CP%" com.clothify.server.ClothifyStandaloneServer

pause

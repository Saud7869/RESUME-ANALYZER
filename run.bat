@echo off
REM Resume Analyzer - Single Command Runner
echo ========================================
echo   Resume Analyzer - Starting Server
echo ========================================
echo.

REM Find and set JAVA_HOME
for /f "tokens=*" %%i in ('where java') do set JAVA_PATH=%%i
for %%i in ("%JAVA_PATH%") do set JAVA_DIR=%%~dpi
set JAVA_DIR=%JAVA_DIR:~0,-5%

REM Check common Java installation paths
if exist "C:\Program Files\Java\jdk-17" (
    set JAVA_HOME=C:\Program Files\Java\jdk-17
) else if exist "C:\Program Files\Java\jdk-17.0.12" (
    set JAVA_HOME=C:\Program Files\Java\jdk-17.0.12
) else (
    REM Try to find JDK in Program Files
    for /d %%i in ("C:\Program Files\Java\jdk*") do set JAVA_HOME=%%i
)

if not defined JAVA_HOME (
    echo ERROR: Could not find Java JDK installation.
    echo Please ensure Java 17 is installed.
    pause
    exit /b 1
)

echo Found Java at: %JAVA_HOME%
echo.

REM Check if JAR exists, if not build it
if not exist "target\resume-analyzer-1.0.0.jar" (
    echo JAR file not found. Building project...
    echo.
    call mvnw.cmd clean package -DskipTests
    if errorlevel 1 (
        echo ERROR: Build failed!
        pause
        exit /b 1
    )
    echo.
    echo Build completed successfully!
    echo.
) else (
    echo JAR file found. Skipping build.
    echo.
)

REM Run the application
echo Starting server on http://localhost:8080
echo Press Ctrl+C to stop the server
echo.
java -jar target\resume-analyzer-1.0.0.jar


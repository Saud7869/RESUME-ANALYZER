# Resume Analyzer - Single Command Runner (PowerShell)
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Resume Analyzer - Starting Server" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Find and set JAVA_HOME
$javaPaths = @(
    "C:\Program Files\Java\jdk-17",
    "C:\Program Files\Java\jdk-17.0.12"
)

$javaHome = $null
foreach ($path in $javaPaths) {
    if (Test-Path $path) {
        $javaHome = $path
        break
    }
}

# If not found, search for any JDK
if (-not $javaHome) {
    $javaDirs = Get-ChildItem "C:\Program Files\Java" -Directory -ErrorAction SilentlyContinue | 
        Where-Object { $_.Name -like "jdk*" } | 
        Sort-Object Name -Descending
    if ($javaDirs) {
        $javaHome = $javaDirs[0].FullName
    }
}

if (-not $javaHome) {
    Write-Host "ERROR: Could not find Java JDK installation." -ForegroundColor Red
    Write-Host "Please ensure Java 17 is installed." -ForegroundColor Red
    exit 1
}

$env:JAVA_HOME = $javaHome
Write-Host "Found Java at: $javaHome" -ForegroundColor Green
Write-Host ""

# Check if JAR exists, if not build it
if (-not (Test-Path "target\resume-analyzer-1.0.0.jar")) {
    Write-Host "JAR file not found. Building project..." -ForegroundColor Yellow
    Write-Host ""
    
    if (-not (Test-Path "mvnw.cmd")) {
        Write-Host "ERROR: Maven wrapper (mvnw.cmd) not found!" -ForegroundColor Red
        exit 1
    }
    
    & .\mvnw.cmd clean package -DskipTests
    if ($LASTEXITCODE -ne 0) {
        Write-Host "ERROR: Build failed!" -ForegroundColor Red
        exit 1
    }
    Write-Host ""
    Write-Host "Build completed successfully!" -ForegroundColor Green
    Write-Host ""
} else {
    Write-Host "JAR file found. Skipping build." -ForegroundColor Green
    Write-Host ""
}

# Run the application
Write-Host "Starting server on http://localhost:8080" -ForegroundColor Cyan
Write-Host "Press Ctrl+C to stop the server" -ForegroundColor Yellow
Write-Host ""
java -jar target\resume-analyzer-1.0.0.jar


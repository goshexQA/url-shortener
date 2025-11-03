# URL Shortener - Compile and Run Script
Write-Host "=== URL Shortener Compiler ===" -ForegroundColor Cyan

# Check Java
if (-not (Get-Command "java" -ErrorAction SilentlyContinue)) {
    Write-Host "ERROR: Java not found! Install Java 11+" -ForegroundColor Red
    exit 1
}

Write-Host "Java version: $((java -version 2>&1)[0])" -ForegroundColor Green

# Clean and compile
if (Test-Path "target/classes") {
    Remove-Item "target/classes\*" -Recurse -Force
    Write-Host "Cleaned target/classes" -ForegroundColor Gray
}

New-Item -ItemType Directory -Path "target/classes" -Force | Out-Null

# Compile step by step (Windows compatible)
Write-Host "Compiling project..." -ForegroundColor Yellow

$steps = @(
    @{Name="Models"; Path="src/main/java/com/urlshortener/model/*.java"; Classpath="."},
    @{Name="Repositories"; Path="src/main/java/com/urlshortener/repository/*.java"; Classpath="target/classes"},
    @{Name="Utilities"; Path="src/main/java/com/urlshortener/util/*.java"; Classpath="target/classes"},
    @{Name="Exceptions"; Path="src/main/java/com/urlshortener/exception/*.java"; Classpath="target/classes"},
    @{Name="Services"; Path="src/main/java/com/urlshortener/service/*.java"; Classpath="target/classes"},
    @{Name="Main Class"; Path="src/main/java/com/urlshortener/*.java"; Classpath="target/classes"}
)

foreach ($step in $steps) {
    Write-Host "Compiling $($step.Name)..." -ForegroundColor Gray -NoNewline
    & javac -d target/classes -cp $step.Classpath $step.Path
    if ($LASTEXITCODE -ne 0) {
        Write-Host " FAILED" -ForegroundColor Red
        Write-Host "Compilation error in $($step.Name)" -ForegroundColor Red
        exit 1
    }
    Write-Host " OK" -ForegroundColor Green
}

# Copy configuration
if (Test-Path "src/main/resources/config.properties") {
    Copy-Item "src/main/resources/config.properties" "target/classes/" -Force
} elseif (Test-Path "config.properties") {
    Copy-Item "config.properties" "target/classes/" -Force
}

Write-Host "✅ COMPILATION SUCCESSFUL!" -ForegroundColor Green
Write-Host "Starting URL Shortener..." -ForegroundColor Cyan
Write-Host ""

# Run the application
& java -cp "target/classes" com.urlshortener.Main

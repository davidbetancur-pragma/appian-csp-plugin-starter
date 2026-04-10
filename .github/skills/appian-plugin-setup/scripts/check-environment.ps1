# Appian Plugin Development - Environment Diagnostic
# Run this script to verify your setup is correct

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Appian Plugin Dev Environment Check" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$allGood = $true

# 1. Check Java
Write-Host "[1/5] Java Installation" -ForegroundColor Yellow
$javaCmd = Get-Command java -ErrorAction SilentlyContinue
if ($javaCmd) {
    $javaVersion = & java -version 2>&1 | Select-Object -First 1
    Write-Host "  OK: Java found at $($javaCmd.Source)" -ForegroundColor Green
    Write-Host "  Version: $javaVersion" -ForegroundColor Gray
} else {
    Write-Host "  FAIL: Java not found in PATH" -ForegroundColor Red
    Write-Host "  Fix: Install JDK 17+ (winget install Microsoft.OpenJDK.17)" -ForegroundColor Gray
    $allGood = $false
}
Write-Host ""

# 2. Check JAVA_HOME
Write-Host "[2/5] JAVA_HOME" -ForegroundColor Yellow
if ($env:JAVA_HOME) {
    if (Test-Path "$env:JAVA_HOME\bin\java.exe") {
        Write-Host "  OK: JAVA_HOME = $env:JAVA_HOME" -ForegroundColor Green
    } else {
        Write-Host "  WARN: JAVA_HOME set but java.exe not found at $env:JAVA_HOME\bin\java.exe" -ForegroundColor DarkYellow
        $allGood = $false
    }
} else {
    Write-Host "  FAIL: JAVA_HOME not set" -ForegroundColor Red
    if ($javaCmd) {
        $suggestedHome = (Split-Path (Split-Path $javaCmd.Source -Parent) -Parent)
        Write-Host "  Fix: `$env:JAVA_HOME = `"$suggestedHome`"" -ForegroundColor Gray
    }
    $allGood = $false
}
Write-Host ""

# 3. Check Maven
Write-Host "[3/5] Maven" -ForegroundColor Yellow
$mvnCmd = Get-Command mvn -ErrorAction SilentlyContinue
if ($mvnCmd) {
    $mvnVersion = & mvn -version 2>&1 | Select-Object -First 1
    Write-Host "  OK: Maven found at $($mvnCmd.Source)" -ForegroundColor Green
    Write-Host "  Version: $mvnVersion" -ForegroundColor Gray
} else {
    Write-Host "  INFO: Maven not installed globally" -ForegroundColor DarkYellow
    # Check for wrapper
    if (Test-Path ".\mvnw.cmd") {
        Write-Host "  OK: Maven Wrapper (mvnw.cmd) found in project" -ForegroundColor Green
    } else {
        Write-Host "  FAIL: No Maven and no Maven Wrapper found" -ForegroundColor Red
        Write-Host "  Fix: Install Maven (winget install Apache.Maven) or add Maven Wrapper" -ForegroundColor Gray
        $allGood = $false
    }
}
Write-Host ""

# 4. Check project structure
Write-Host "[4/5] Project Structure" -ForegroundColor Yellow
$requiredFiles = @(
    "pom.xml",
    "src\main\resources\appian-plugin.xml"
)
foreach ($file in $requiredFiles) {
    if (Test-Path $file) {
        Write-Host "  OK: $file" -ForegroundColor Green
    } else {
        Write-Host "  MISSING: $file" -ForegroundColor Red
        $allGood = $false
    }
}

$javaSources = Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse -ErrorAction SilentlyContinue
if ($javaSources) {
    Write-Host "  OK: $($javaSources.Count) Java source file(s) found" -ForegroundColor Green
} else {
    Write-Host "  WARN: No Java source files found in src\main\java" -ForegroundColor DarkYellow
}
Write-Host ""

# 5. Check SDK versions in pom.xml
Write-Host "[5/5] SDK Versions (pom.xml)" -ForegroundColor Yellow
if (Test-Path "pom.xml") {
    $pomContent = Get-Content "pom.xml" -Raw
    if ($pomContent -match "connected-systems-core") {
        Write-Host "  OK: connected-systems-core dependency found" -ForegroundColor Green
    } else {
        Write-Host "  WARN: connected-systems-core not found in pom.xml" -ForegroundColor DarkYellow
    }
    if ($pomContent -match "connected-systems-client") {
        Write-Host "  OK: connected-systems-client dependency found" -ForegroundColor Green
    } else {
        Write-Host "  WARN: connected-systems-client not found in pom.xml" -ForegroundColor DarkYellow
    }
}
Write-Host ""

# Summary
Write-Host "========================================" -ForegroundColor Cyan
if ($allGood) {
    Write-Host " All checks passed! Ready to build." -ForegroundColor Green
    Write-Host " Run: .\mvnw.cmd clean package" -ForegroundColor Gray
} else {
    Write-Host " Some checks failed. Fix the issues above." -ForegroundColor Red
}
Write-Host "========================================" -ForegroundColor Cyan

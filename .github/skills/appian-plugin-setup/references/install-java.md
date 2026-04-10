# Install Java JDK for Appian Plugin Development

## Windows

### Option 1: Microsoft OpenJDK (Recommended)
```powershell
# Using winget (Windows Package Manager)
winget install Microsoft.OpenJDK.17
```

### Option 2: Eclipse Temurin (Adoptium)
```powershell
winget install EclipseAdoptium.Temurin.17.JDK
```

### Option 3: Manual Download
1. Go to https://learn.microsoft.com/en-us/java/openjdk/download
2. Download JDK 17 for Windows x64
3. Run the installer
4. Verify: `java -version`

## Set JAVA_HOME

After installation, set `JAVA_HOME`:

```powershell
# Find where Java was installed
$javaPath = (Get-Command java).Source
$javaHome = (Split-Path (Split-Path $javaPath -Parent) -Parent)
Write-Host "JAVA_HOME: $javaHome"

# Set permanently for current user
[System.Environment]::SetEnvironmentVariable("JAVA_HOME", $javaHome, "User")

# Set for current session
$env:JAVA_HOME = $javaHome

# Verify
java -version
```

## Verify Installation

```powershell
java -version
# Expected: openjdk version "17.x.x" or similar

$env:JAVA_HOME
# Expected: C:\Program Files\Microsoft\jdk-17.x.x-hotspot (or similar)
```

## Minimum Version Required

- **Java 17** is required for Appian plugins targeting version 26.3
- Java 11 may work for older Appian versions but is not recommended

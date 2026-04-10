# Install Maven for Appian Plugin Development

## Windows

### Option 1: winget (Recommended)
```powershell
winget install Apache.Maven
```

### Option 2: Chocolatey
```powershell
choco install maven
```

### Option 3: Manual Installation
1. Download Maven from https://maven.apache.org/download.cgi (Binary zip archive)
2. Extract to `C:\Program Files\Apache\maven` (or your preferred location)
3. Add to PATH:

```powershell
# Set M2_HOME
[System.Environment]::SetEnvironmentVariable("M2_HOME", "C:\Program Files\Apache\maven", "User")

# Add to PATH
$currentPath = [System.Environment]::GetEnvironmentVariable("PATH", "User")
$newPath = "$currentPath;C:\Program Files\Apache\maven\bin"
[System.Environment]::SetEnvironmentVariable("PATH", $newPath, "User")
```

4. Restart terminal and verify:
```powershell
mvn -version
```

## Verify Installation

```powershell
mvn -version
# Expected output:
# Apache Maven 3.9.x
# Maven home: C:\...\maven
# Java version: 17.x.x
```

## Alternative: Use Maven Wrapper

If you don't want to install Maven globally, use the **Maven Wrapper** instead.
The wrapper downloads and uses a specific Maven version per-project.
See [Maven Wrapper Setup](./maven-wrapper-setup.md).

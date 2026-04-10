---
name: appian-plugin-setup
description: 'Install and configure the development environment for Appian plugin development. Use when: setting up Appian SDK, installing Java JDK, installing Maven, configuring Maven Wrapper, resolving build errors, fixing dependency issues, checking Java version, verifying build tools, preparing environment for Appian connected system plugin development, troubleshooting mvn not found, JAVA_HOME not set.'
argument-hint: 'Describe what you need: full setup, fix build issue, or install specific tool'
---

# Appian Plugin Development Environment Setup

## When to Use

- Setting up a new machine for Appian plugin development
- Resolving build errors (`mvn not found`, `JAVA_HOME not set`, dependency resolution failures)
- Installing or upgrading Java JDK, Maven, or Gradle
- Configuring Maven Wrapper in an existing project
- Fixing SDK dependency download issues
- Verifying the development environment is correctly configured

## Prerequisites

| Tool | Required Version | Purpose |
|------|-----------------|---------|
| Java JDK | 17+ | Compile and run plugin code |
| Maven | 3.8+ (or use Maven Wrapper) | Build and dependency management |
| Git | Any recent | Version control |

## Procedure

### Step 1: Verify Java Installation

Run the diagnostic script to check the current environment state:

```powershell
# Check if Java is installed and which version
java -version

# Check JAVA_HOME
$env:JAVA_HOME

# Find Java location
(Get-Command java -ErrorAction SilentlyContinue).Source
```

**If Java is NOT installed**, follow the [Java installation guide](./references/install-java.md).

**If Java IS installed but JAVA_HOME is not set**:
```powershell
# Find Java path and derive JAVA_HOME
$javaPath = (Get-Command java).Source
$javaHome = (Split-Path (Split-Path $javaPath -Parent) -Parent)

# Set for current session
$env:JAVA_HOME = $javaHome

# Set permanently (user level)
[System.Environment]::SetEnvironmentVariable("JAVA_HOME", $javaHome, "User")
```

### Step 2: Verify Maven Installation

```powershell
# Check if Maven is installed
mvn -version

# If not found, check common locations
Get-Command mvn* -ErrorAction SilentlyContinue
```

**If Maven is NOT installed**, you have two options:
1. **Maven Wrapper (recommended)** — No global installation needed. See [Maven Wrapper setup](./references/maven-wrapper-setup.md).
2. **Global Maven install** — See [Maven installation guide](./references/install-maven.md).

### Step 3: Configure Maven Wrapper (if no global Maven)

If the project doesn't have a Maven Wrapper yet, set it up:

1. Create `.mvn/wrapper/maven-wrapper.properties` with the content from [maven-wrapper.properties template](./assets/maven-wrapper.properties)
2. Create `mvnw.cmd` (Windows) from [mvnw.cmd template](./assets/mvnw.cmd)
3. Test: `.\mvnw.cmd --version`

### Step 4: Verify SDK Dependencies Resolve

```powershell
# Set JAVA_HOME if needed
$env:JAVA_HOME = "C:\Path\To\JDK"

# Test dependency resolution
.\mvnw.cmd dependency:resolve
```

**Common errors and fixes:**

| Error | Cause | Fix |
|-------|-------|-----|
| `Unknown host maven.appian.com` | Appian's Maven repo is down or unreachable | Use Maven Central — SDK artifacts are published there since 2019 |
| `Could not resolve com.appian:connected-systems-core:2.0.0` | Wrong version number | Use version `1.10.0` (latest as of 2026) |
| `Could not resolve com.appian:connected-systems-client:2.0.0` | Wrong version number | Use version `1.4.0` (latest as of 2026) |
| `JAVA_HOME not found` | Environment variable not set | Set `$env:JAVA_HOME` to JDK path |
| `invalid target release: 17` | Using older JDK | Install JDK 17+ |

### Step 5: Test Full Build

```powershell
$env:JAVA_HOME = "C:\Path\To\JDK"
.\mvnw.cmd clean package -DskipTests
```

Expected output: `BUILD SUCCESS` and a JAR file in `target/`.

### Step 6: Verify Plugin JAR Contents

```powershell
# List JAR contents to verify structure
jar tf target\*.jar | Select-String "appian-plugin|META-INF|templates"
```

Expected entries:
- `appian-plugin.xml` in resources root
- `META-INF/MANIFEST.MF` with `Spring-Context` entry
- `META-INF/lib/` with runtime dependencies
- Your template `.class` files

## Environment Diagnostic Script

Run the full diagnostic to check everything at once. See [diagnostic script](./scripts/check-environment.ps1).

## SDK Version Reference

| Artifact | Latest Version | Maven Central |
|----------|---------------|---------------|
| `connected-systems-core` | 1.10.0 (Feb 2026) | Yes |
| `connected-systems-client` | 1.4.0 (Feb 2026) | Yes |

**Do NOT use** `maven.appian.com` repository — all artifacts are available on Maven Central.

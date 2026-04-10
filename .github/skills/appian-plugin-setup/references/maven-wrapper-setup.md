# Maven Wrapper Setup

The Maven Wrapper allows you to build the project **without installing Maven globally**. It downloads the correct Maven version automatically.

## Files Required

### 1. `.mvn/wrapper/maven-wrapper.properties`

```properties
distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip
wrapperUrl=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar
```

### 2. `mvnw.cmd` (Windows)

The wrapper batch script for Windows. This script:
- Validates JAVA_HOME is set
- Downloads the Maven Wrapper JAR if not present
- Downloads the specified Maven distribution
- Executes Maven with all passed arguments

## Usage

```powershell
# Set JAVA_HOME first
$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-17.x.x-hotspot"

# Run Maven commands via wrapper
.\mvnw.cmd clean compile
.\mvnw.cmd clean package
.\mvnw.cmd dependency:resolve
.\mvnw.cmd --version
```

## First Run

On first run, the wrapper will:
1. Download `maven-wrapper-3.2.0.jar` to `.mvn/wrapper/`
2. Download `apache-maven-3.9.6` to `~/.m2/wrapper/`
3. Execute the requested Maven command

This may take 1-2 minutes the first time.

## Troubleshooting

| Issue | Fix |
|-------|-----|
| `JAVA_HOME not found` | Set `$env:JAVA_HOME` before running |
| `Cannot download wrapper JAR` | Check internet connection / proxy settings |
| `Permission denied` | Run terminal as Administrator |
| `mvnw.cmd is not recognized` | Make sure you're in the project root directory |

## Commit to Version Control

Always commit these files to Git:
- `.mvn/wrapper/maven-wrapper.properties` — yes
- `.mvn/wrapper/maven-wrapper.jar` — optional (auto-downloaded)
- `mvnw.cmd` — yes

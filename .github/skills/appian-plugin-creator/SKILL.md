---
name: appian-plugin-creator
description: 'Create Appian Connected System Plugins from scratch. Use when: building Appian plugin, creating connected system, creating integration template, scaffolding Appian CSP project, generating appian-plugin.xml, creating SimpleConnectedSystemTemplate, creating SimpleIntegrationTemplate. Generates full Maven project structure with Java source, plugin descriptor, and build configuration.'
argument-hint: 'Describe the plugin: name, what API/system it connects to, and what operations it needs'
---

# Appian Plugin Creator

## When to Use

- The user wants to create a new Appian Connected System Plugin (CSP)
- The user needs to scaffold a new integration with an external API/service for Appian
- The user wants to add new integration templates to an existing plugin
- The user asks about Appian plugin structure, appian-plugin.xml, or connected system templates

## Plugin Architecture Overview

An Appian Connected System Plugin consists of:

1. **Connected System Template** — Defines shared connection config (URL, credentials, auth)
2. **Integration Templates** — Define individual operations (GET, POST, etc.) using the connection
3. **Plugin Descriptor** (`appian-plugin.xml`) — Registers components with Appian
4. **Maven/Gradle build** — Packages everything into a deployable JAR

## Procedure

### Step 1: Gather Requirements

Ask the user (if not already specified):
- **Plugin name**: e.g., "Salesforce Connector", "Stripe Payments"
- **Target API/service**: What external system does it connect to?
- **Authentication type**: API Key, OAuth 2.0, Basic Auth, or custom
- **Operations needed**: List of integrations (e.g., "Get Users", "Create Order", "Send Notification")
- **Read vs Write**: Which operations are read-only (GET) and which modify data (POST/PUT/DELETE)?

### Step 2: Create Project Structure

Generate files following this structure:

```
<project-root>/
├── .gitignore
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw.cmd
├── pom.xml
├── README.md
└── src/main/
    ├── java/<package-path>/templates/
    │   ├── <Name>ConnectedSystemTemplate.java
    │   ├── <Name>GetIntegrationTemplate.java
    │   └── <Name>PostIntegrationTemplate.java
    └── resources/
        └── appian-plugin.xml
```

### Step 3: Create pom.xml

Use the template at [pom.xml template](./assets/pom-template.xml) as base. Key points:
- `groupId`: Use the organization's domain reversed (e.g., `com.example.appian`)
- `artifactId`: Lowercase kebab-case plugin name
- SDK versions: Use `connected-systems-core` version **1.10.0** and `connected-systems-client` version **1.4.0** (latest as of 2026)
- Java 17 target
- Include Maven Wrapper for portability

### Step 4: Create appian-plugin.xml

Use the template at [appian-plugin.xml template](./assets/appian-plugin-template.xml). Key rules:
- `key` attribute must be globally unique (use reverse domain: `com.company.pluginname`)
- `application-version min` should be `26.3` for Appian 26.3
- Each `<integration-template>` must be nested inside its `<connected-system-template>`
- `class` attributes must match the fully qualified Java class names

### Step 5: Create Connected System Template

Use [ConnectedSystem reference](./references/connected-system-guide.md). Key points:
- Extend `SimpleConnectedSystemTemplate`
- Annotate with `@TemplateId(name = "...")`  matching the key in appian-plugin.xml
- Define connection properties (URL, credentials) in `getConfiguration()`
- Use `masked(true)` for sensitive fields (API keys, passwords)
- Use `isRequired(true)` for mandatory fields
- Export property key constants as `public static final String` for integration templates to reference

### Step 6: Create Integration Templates

Use [Integration template reference](./references/integration-template-guide.md). Key points:
- Extend `SimpleIntegrationTemplate`
- Annotate with `@TemplateId(name = "...")` matching the key in appian-plugin.xml
- Use `@IntegrationTemplateType(IntegrationTemplateRequestPolicy.READ)` for GET operations
- Use `@IntegrationTemplateType(IntegrationTemplateRequestPolicy.WRITE)` for POST/PUT/DELETE
- Access connected system config via `connectedSystemConfiguration.getValue(KEY)`
- Always include `IntegrationDesignerDiagnostic` with execution time, request, and response info
- Handle errors with `IntegrationError.builder()` and return `IntegrationResponse.forError()`

### Step 7: Build and Validate

```bash
.\mvnw.cmd clean package
```

The output JAR goes to `target/<artifactId>-<version>.jar`.

### Step 8: Deployment Instructions

Tell the user:
1. Copy the JAR to `<APPIAN_HOME>/_admin/plugins/`
2. Appian auto-detects the plugin (or restart the service)
3. In Appian Designer, create a Connected System and select the new template
4. Create Integrations using the registered integration templates

## SDK API Quick Reference

### Property Builders (use in getConfiguration)

| Method | Description |
|--------|-------------|
| `textProperty(key)` | Simple text input |
| `integerProperty(key)` | Integer input |
| `booleanProperty(key)` | Boolean toggle |
| `listProperty(key)` | Dropdown list |
| `documentProperty(key)` | Document upload |
| `.label("...")` | Display label |
| `.description("...")` | Help text |
| `.isRequired(true)` | Mark as required |
| `.masked(true)` | Hide value (for secrets) |
| `.isExpressionable(true)` | Allow Appian expressions |
| `.instructionText("...")` | Instruction text shown to designer |

### IntegrationResponse

| Method | Description |
|--------|-------------|
| `IntegrationResponse.forSuccess(resultMap)` | Successful response |
| `IntegrationResponse.forError(error)` | Error response |
| `.withDiagnostic(diagnostic)` | Attach diagnostics |

### IntegrationDesignerDiagnostic

| Method | Description |
|--------|-------------|
| `.addExecutionTimeDiagnostic(ms)` | Execution time in milliseconds |
| `.addRequestDiagnostic(map)` | Request details (URL, headers, body) |
| `.addResponseDiagnostic(map)` | Response details (status, body) |

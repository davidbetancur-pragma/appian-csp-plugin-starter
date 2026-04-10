# Connected System Template Guide

## Overview

A Connected System Template defines **how** your plugin connects to an external system. It stores shared configuration (URLs, credentials, auth tokens) that all integration templates within the plugin can access.

## Class Structure

```java
package com.example.templates;

import com.appian.connectedsystems.simplified.sdk.SimpleConnectedSystemTemplate;
import com.appian.connectedsystems.simplified.sdk.configuration.SimpleConfiguration;
import com.appian.connectedsystems.templateframework.sdk.ExecutionContext;
import com.appian.connectedsystems.templateframework.sdk.TemplateId;

@TemplateId(name = "MyConnectedSystem")
public class MyConnectedSystemTemplate extends SimpleConnectedSystemTemplate {

    // Export keys as public constants for integration templates
    public static final String API_URL_KEY = "apiUrl";
    public static final String API_KEY_KEY = "apiKey";

    @Override
    protected SimpleConfiguration getConfiguration(
            SimpleConfiguration simpleConfiguration,
            ExecutionContext executionContext) {

        return simpleConfiguration.setProperties(
                textProperty(API_URL_KEY)
                        .label("API Base URL")
                        .description("Base URL of the external service")
                        .isRequired(true)
                        .instructionText("Example: https://api.service.com/v1")
                        .build(),

                textProperty(API_KEY_KEY)
                        .label("API Key")
                        .description("Authentication key for the service")
                        .isRequired(true)
                        .masked(true)
                        .build()
        );
    }
}
```

## Authentication Patterns

### API Key Authentication
```java
textProperty(API_KEY_KEY)
        .label("API Key")
        .masked(true)
        .isRequired(true)
        .build()
```

### Basic Authentication
```java
textProperty(USERNAME_KEY)
        .label("Username")
        .isRequired(true)
        .build(),
textProperty(PASSWORD_KEY)
        .label("Password")
        .masked(true)
        .isRequired(true)
        .build()
```

### OAuth 2.0 (Client Credentials)
```java
textProperty(CLIENT_ID_KEY)
        .label("Client ID")
        .isRequired(true)
        .build(),
textProperty(CLIENT_SECRET_KEY)
        .label("Client Secret")
        .masked(true)
        .isRequired(true)
        .build(),
textProperty(TOKEN_URL_KEY)
        .label("Token URL")
        .isRequired(true)
        .instructionText("OAuth 2.0 token endpoint")
        .build()
```

## Key Rules

1. **@TemplateId** `name` must match `key` in `appian-plugin.xml`
2. **Property keys** must be unique within the connected system
3. **Export keys as constants** (`public static final String`) so integration templates can access them
4. Use **`masked(true)`** for any sensitive field (passwords, tokens, secrets)
5. Use **`instructionText()`** to guide the designer with examples
6. Use **`isRequired(true)`** for fields that are mandatory for the connection to work

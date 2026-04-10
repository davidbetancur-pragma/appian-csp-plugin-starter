# Integration Template Guide

## Overview

An Integration Template defines a **single operation** (e.g., "Get Users", "Create Record") that uses the parent Connected System's configuration to interact with an external service.

## Class Structure (READ operation)

```java
package com.example.templates;

import static com.example.templates.MyConnectedSystemTemplate.API_KEY_KEY;
import static com.example.templates.MyConnectedSystemTemplate.API_URL_KEY;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

import com.appian.connectedsystems.simplified.sdk.SimpleIntegrationTemplate;
import com.appian.connectedsystems.simplified.sdk.configuration.SimpleConfiguration;
import com.appian.connectedsystems.templateframework.sdk.ExecutionContext;
import com.appian.connectedsystems.templateframework.sdk.IntegrationError;
import com.appian.connectedsystems.templateframework.sdk.IntegrationResponse;
import com.appian.connectedsystems.templateframework.sdk.TemplateId;
import com.appian.connectedsystems.templateframework.sdk.configuration.PropertyPath;
import com.appian.connectedsystems.templateframework.sdk.diagnostics.IntegrationDesignerDiagnostic;
import com.appian.connectedsystems.templateframework.sdk.metadata.IntegrationTemplateRequestPolicy;
import com.appian.connectedsystems.templateframework.sdk.metadata.IntegrationTemplateType;

@TemplateId(name = "MyGetDataIntegration")
@IntegrationTemplateType(IntegrationTemplateRequestPolicy.READ)
public class MyGetDataIntegrationTemplate extends SimpleIntegrationTemplate {

    public static final String ENDPOINT_KEY = "endpoint";

    @Override
    protected SimpleConfiguration getConfiguration(
            SimpleConfiguration integrationConfiguration,
            SimpleConfiguration connectedSystemConfiguration,
            PropertyPath propertyPath,
            ExecutionContext executionContext) {

        return integrationConfiguration.setProperties(
                textProperty(ENDPOINT_KEY)
                        .label("Endpoint")
                        .description("Relative path to query")
                        .isRequired(true)
                        .build()
        );
    }

    @Override
    protected IntegrationResponse execute(
            SimpleConfiguration integrationConfiguration,
            SimpleConfiguration connectedSystemConfiguration,
            ExecutionContext executionContext) {

        // 1. Read configuration
        String apiUrl = connectedSystemConfiguration.getValue(API_URL_KEY);
        String apiKey = connectedSystemConfiguration.getValue(API_KEY_KEY);
        String endpoint = integrationConfiguration.getValue(ENDPOINT_KEY);

        // 2. Build diagnostics map
        Map<String, Object> requestDiagnostic = new HashMap<>();
        requestDiagnostic.put("URL", apiUrl + endpoint);
        requestDiagnostic.put("Method", "GET");

        final long start = System.currentTimeMillis();

        try {
            // 3. Execute HTTP call
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl + endpoint))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            final long executionTime = System.currentTimeMillis() - start;

            // 4. Build result map
            Map<String, Object> result = new HashMap<>();
            result.put("statusCode", response.statusCode());
            result.put("body", response.body());

            // 5. Build diagnostics
            Map<String, Object> responseDiagnostic = new HashMap<>();
            responseDiagnostic.put("Status Code", response.statusCode());

            IntegrationDesignerDiagnostic diagnostic = IntegrationDesignerDiagnostic.builder()
                    .addExecutionTimeDiagnostic(executionTime)
                    .addRequestDiagnostic(requestDiagnostic)
                    .addResponseDiagnostic(responseDiagnostic)
                    .build();

            // 6. Return success
            return IntegrationResponse
                    .forSuccess(result)
                    .withDiagnostic(diagnostic)
                    .build();

        } catch (IOException | InterruptedException e) {
            final long executionTime = System.currentTimeMillis() - start;

            IntegrationDesignerDiagnostic diagnostic = IntegrationDesignerDiagnostic.builder()
                    .addExecutionTimeDiagnostic(executionTime)
                    .addRequestDiagnostic(requestDiagnostic)
                    .build();

            IntegrationError error = IntegrationError.builder()
                    .title("HTTP Request Error")
                    .message(e.getMessage())
                    .build();

            return IntegrationResponse
                    .forError(error)
                    .withDiagnostic(diagnostic)
                    .build();
        }
    }
}
```

## WRITE Operation Differences

For POST/PUT/DELETE operations, change:
- `@IntegrationTemplateType(IntegrationTemplateRequestPolicy.WRITE)`
- Add a request body property: `textProperty(BODY_KEY).isExpressionable(true)`
- Use `HttpRequest.BodyPublishers.ofString(body)` with `.POST()`, `.PUT()`, or `.DELETE()`

## Request Policy

| Policy | Use When | Side Effects |
|--------|----------|--------------|
| `READ` | Fetching data (GET) | No side effects — safe to call during design time |
| `WRITE` | Creating/updating/deleting (POST, PUT, DELETE) | Has side effects — only called on explicit execution |

## Common Property Types for Integration Configuration

```java
// Text input with expression support (accepts Appian expressions at runtime)
textProperty("searchQuery")
        .label("Search Query")
        .isExpressionable(true)
        .build()

// Integer input
integerProperty("limit")
        .label("Max Results")
        .build()

// Boolean toggle
booleanProperty("includeDeleted")
        .label("Include Deleted Records")
        .build()

// Dropdown list
listProperty("httpMethod")
        .label("HTTP Method")
        .choices("GET", "POST", "PUT", "DELETE")
        .build()
```

## Diagnostics Best Practices

Always provide diagnostics — they appear in Appian Designer and are essential for debugging:

1. **Execution time**: Always measure and report `executionTime`
2. **Request diagnostic**: Log URL, method, headers (never log secrets)
3. **Response diagnostic**: Log status code, response size
4. **Error messages**: Be descriptive — include HTTP status codes and error bodies

## Key Rules

1. **@TemplateId** `name` must match `key` in `appian-plugin.xml`
2. **@IntegrationTemplateType** is required — use READ or WRITE appropriately
3. **Import connected system keys** with `static import` from the connected system template
4. **Never log secrets** (API keys, passwords) in diagnostics
5. **Always handle exceptions** and return `IntegrationResponse.forError()`
6. **Always include diagnostics** with every response (success and error)

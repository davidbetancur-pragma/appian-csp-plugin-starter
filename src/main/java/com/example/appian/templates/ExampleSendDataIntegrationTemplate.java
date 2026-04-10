package com.example.appian.templates;

import static com.example.appian.templates.ExampleConnectedSystemTemplate.API_KEY_KEY;
import static com.example.appian.templates.ExampleConnectedSystemTemplate.API_URL_KEY;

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

@TemplateId(name = "ExampleSendDataIntegration")
@IntegrationTemplateType(IntegrationTemplateRequestPolicy.WRITE)
public class ExampleSendDataIntegrationTemplate extends SimpleIntegrationTemplate {

    public static final String ENDPOINT_KEY = "endpoint";
    public static final String REQUEST_BODY_KEY = "requestBody";

    @Override
    protected SimpleConfiguration getConfiguration(
            SimpleConfiguration integrationConfiguration,
            SimpleConfiguration connectedSystemConfiguration,
            PropertyPath propertyPath,
            ExecutionContext executionContext) {

        return integrationConfiguration.setProperties(
                textProperty(ENDPOINT_KEY)
                        .label("Endpoint")
                        .description("Ruta relativa del endpoint al que enviar datos. Ejemplo: /users")
                        .isRequired(true)
                        .build(),

                textProperty(REQUEST_BODY_KEY)
                        .label("Request Body (JSON)")
                        .description("Cuerpo de la solicitud en formato JSON")
                        .isRequired(true)
                        .isExpressionable(true)
                        .build()
        );
    }

    @Override
    protected IntegrationResponse execute(
            SimpleConfiguration integrationConfiguration,
            SimpleConfiguration connectedSystemConfiguration,
            ExecutionContext executionContext) {

        String apiUrl = connectedSystemConfiguration.getValue(API_URL_KEY);
        String apiKey = connectedSystemConfiguration.getValue(API_KEY_KEY);
        String endpoint = integrationConfiguration.getValue(ENDPOINT_KEY);
        String requestBody = integrationConfiguration.getValue(REQUEST_BODY_KEY);

        Map<String, Object> requestDiagnostic = new HashMap<>();
        requestDiagnostic.put("URL", apiUrl + endpoint);
        requestDiagnostic.put("Method", "POST");
        requestDiagnostic.put("Body", requestBody);

        final long start = System.currentTimeMillis();

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl + endpoint))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            final long executionTime = System.currentTimeMillis() - start;

            Map<String, Object> result = new HashMap<>();
            result.put("statusCode", response.statusCode());
            result.put("body", response.body());
            result.put("headers", response.headers().map());

            Map<String, Object> responseDiagnostic = new HashMap<>();
            responseDiagnostic.put("Status Code", response.statusCode());

            IntegrationDesignerDiagnostic diagnostic = IntegrationDesignerDiagnostic.builder()
                    .addExecutionTimeDiagnostic(executionTime)
                    .addRequestDiagnostic(requestDiagnostic)
                    .addResponseDiagnostic(responseDiagnostic)
                    .build();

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
                    .title("Error en la solicitud HTTP")
                    .message(e.getMessage())
                    .build();

            return IntegrationResponse
                    .forError(error)
                    .withDiagnostic(diagnostic)
                    .build();
        }
    }
}

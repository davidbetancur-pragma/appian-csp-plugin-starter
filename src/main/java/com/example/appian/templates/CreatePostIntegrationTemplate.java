package com.example.appian.templates;

import static com.example.appian.templates.JsonPlaceholderConnectedSystemTemplate.BASE_URL_KEY;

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

@TemplateId(name = "CreatePost")
@IntegrationTemplateType(IntegrationTemplateRequestPolicy.WRITE)
public class CreatePostIntegrationTemplate extends SimpleIntegrationTemplate {

    public static final String TITLE_KEY = "title";
    public static final String BODY_KEY = "body";
    public static final String USER_ID_KEY = "userId";

    @Override
    protected SimpleConfiguration getConfiguration(
            SimpleConfiguration integrationConfiguration,
            SimpleConfiguration connectedSystemConfiguration,
            PropertyPath propertyPath,
            ExecutionContext executionContext) {

        return integrationConfiguration.setProperties(
                integerProperty(USER_ID_KEY)
                        .label("User ID")
                        .description("ID del usuario autor del post (1-10)")
                        .isRequired(true)
                        .isExpressionable(true)
                        .build(),

                textProperty(TITLE_KEY)
                        .label("Título")
                        .description("Título del nuevo post")
                        .isRequired(true)
                        .isExpressionable(true)
                        .build(),

                textProperty(BODY_KEY)
                        .label("Contenido")
                        .description("Cuerpo del nuevo post")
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

        String baseUrl = connectedSystemConfiguration.getValue(BASE_URL_KEY);
        Integer userId = integrationConfiguration.getValue(USER_ID_KEY);
        String title = integrationConfiguration.getValue(TITLE_KEY);
        String body = integrationConfiguration.getValue(BODY_KEY);

        String url = baseUrl + "/posts";

        // Build JSON payload manually to avoid extra dependencies
        String jsonBody = String.format(
                "{\"title\":\"%s\",\"body\":\"%s\",\"userId\":%d}",
                title.replace("\"", "\\\""),
                body.replace("\"", "\\\""),
                userId
        );

        Map<String, Object> requestDiagnostic = new HashMap<>();
        requestDiagnostic.put("URL", url);
        requestDiagnostic.put("Method", "POST");
        requestDiagnostic.put("Body", jsonBody);

        final long start = System.currentTimeMillis();

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            final long executionTime = System.currentTimeMillis() - start;

            Map<String, Object> responseDiagnostic = new HashMap<>();
            responseDiagnostic.put("Status Code", response.statusCode());

            IntegrationDesignerDiagnostic diagnostic = IntegrationDesignerDiagnostic.builder()
                    .addExecutionTimeDiagnostic(executionTime)
                    .addRequestDiagnostic(requestDiagnostic)
                    .addResponseDiagnostic(responseDiagnostic)
                    .build();

            Map<String, Object> result = new HashMap<>();
            result.put("statusCode", response.statusCode());
            result.put("createdPost", response.body());

            return IntegrationResponse.forSuccess(result).withDiagnostic(diagnostic).build();

        } catch (IOException | InterruptedException e) {
            final long executionTime = System.currentTimeMillis() - start;

            IntegrationDesignerDiagnostic diagnostic = IntegrationDesignerDiagnostic.builder()
                    .addExecutionTimeDiagnostic(executionTime)
                    .addRequestDiagnostic(requestDiagnostic)
                    .build();

            return IntegrationResponse
                    .forError(IntegrationError.builder().title("Error HTTP").message(e.getMessage()).build())
                    .withDiagnostic(diagnostic)
                    .build();
        }
    }
}

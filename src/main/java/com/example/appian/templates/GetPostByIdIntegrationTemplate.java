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

@TemplateId(name = "GetPostById")
@IntegrationTemplateType(IntegrationTemplateRequestPolicy.READ)
public class GetPostByIdIntegrationTemplate extends SimpleIntegrationTemplate {

    public static final String POST_ID_KEY = "postId";

    @Override
    protected SimpleConfiguration getConfiguration(
            SimpleConfiguration integrationConfiguration,
            SimpleConfiguration connectedSystemConfiguration,
            PropertyPath propertyPath,
            ExecutionContext executionContext) {

        return integrationConfiguration.setProperties(
                integerProperty(POST_ID_KEY)
                        .label("Post ID")
                        .description("ID del post a consultar (1-100)")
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
        Integer postId = integrationConfiguration.getValue(POST_ID_KEY);

        String url = baseUrl + "/posts/" + postId;

        Map<String, Object> requestDiagnostic = new HashMap<>();
        requestDiagnostic.put("URL", url);
        requestDiagnostic.put("Method", "GET");

        final long start = System.currentTimeMillis();

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/json")
                    .GET()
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

            if (response.statusCode() == 404) {
                return IntegrationResponse
                        .forError(IntegrationError.builder()
                                .title("Post no encontrado")
                                .message("No existe un post con ID " + postId)
                                .build())
                        .withDiagnostic(diagnostic)
                        .build();
            }

            Map<String, Object> result = new HashMap<>();
            result.put("statusCode", response.statusCode());
            result.put("post", response.body());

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

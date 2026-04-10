package com.example.appian.templates;

import com.appian.connectedsystems.simplified.sdk.SimpleConnectedSystemTemplate;
import com.appian.connectedsystems.simplified.sdk.configuration.SimpleConfiguration;
import com.appian.connectedsystems.templateframework.sdk.ExecutionContext;
import com.appian.connectedsystems.templateframework.sdk.TemplateId;

@TemplateId(name = "JsonPlaceholderConnectedSystem")
public class JsonPlaceholderConnectedSystemTemplate extends SimpleConnectedSystemTemplate {

    public static final String BASE_URL_KEY = "baseUrl";

    @Override
    protected SimpleConfiguration getConfiguration(
            SimpleConfiguration simpleConfiguration,
            ExecutionContext executionContext) {

        return simpleConfiguration.setProperties(
                textProperty(BASE_URL_KEY)
                        .label("Base URL")
                        .description("URL base de la API de JSONPlaceholder")
                        .isRequired(true)
                        .instructionText("URL por defecto: https://jsonplaceholder.typicode.com")
                        .build()
        );
    }
}

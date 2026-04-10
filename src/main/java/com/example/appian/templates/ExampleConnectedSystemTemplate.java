package com.example.appian.templates;

import com.appian.connectedsystems.simplified.sdk.SimpleConnectedSystemTemplate;
import com.appian.connectedsystems.simplified.sdk.configuration.SimpleConfiguration;
import com.appian.connectedsystems.templateframework.sdk.ExecutionContext;
import com.appian.connectedsystems.templateframework.sdk.TemplateId;

@TemplateId(name = "ExampleConnectedSystem")
public class ExampleConnectedSystemTemplate extends SimpleConnectedSystemTemplate {

    public static final String API_URL_KEY = "apiUrl";
    public static final String API_KEY_KEY = "apiKey";

    @Override
    protected SimpleConfiguration getConfiguration(
            SimpleConfiguration simpleConfiguration,
            ExecutionContext executionContext) {

        return simpleConfiguration.setProperties(
                textProperty(API_URL_KEY)
                        .label("API Base URL")
                        .description("La URL base del servicio externo al que se conectara el plugin. Ejemplo: https://api.example.com/v1")
                        .isRequired(true)
                        .instructionText("Ingrese la URL base de la API externa")
                        .build(),

                textProperty(API_KEY_KEY)
                        .label("API Key")
                        .description("Clave de autenticacion para el servicio externo")
                        .isRequired(true)
                        .masked(true)
                        .instructionText("Ingrese su API Key")
                        .build()
        );
    }
}

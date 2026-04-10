---
applyTo: 'src/main/java/**/*.java'
---

# Convenciones de código — Appian Plugin

Este es un proyecto de **Appian Connected System Plugin**. Al editar archivos Java, sigue estas reglas:

## Estructura de clases

- **Connected System Templates** deben extender `SimpleConnectedSystemTemplate` y llevar `@TemplateId`
- **Integration Templates** deben extender `SimpleIntegrationTemplate` y llevar `@TemplateId` + `@IntegrationTemplateType`
- Los **property keys** siempre deben declararse como `public static final String`

## Imports requeridos

Para Connected Systems:
- `com.appian.connectedsystems.simplified.sdk.SimpleConnectedSystemTemplate`
- `com.appian.connectedsystems.simplified.sdk.configuration.SimpleConfiguration`
- `com.appian.connectedsystems.templateframework.sdk.TemplateId`

Para Integrations:
- `com.appian.connectedsystems.simplified.sdk.SimpleIntegrationTemplate`
- `com.appian.connectedsystems.templateframework.sdk.IntegrationResponse`
- `com.appian.connectedsystems.templateframework.sdk.diagnostics.IntegrationDesignerDiagnostic`
- `com.appian.connectedsystems.templateframework.sdk.metadata.IntegrationTemplateRequestPolicy`
- `com.appian.connectedsystems.templateframework.sdk.metadata.IntegrationTemplateType`

## Reglas críticas

1. El `name` en `@TemplateId` debe coincidir con el atributo `key` en `appian-plugin.xml`
2. Usar `masked(true)` en TODOS los campos sensibles (API keys, contraseñas, tokens)
3. Siempre incluir `IntegrationDesignerDiagnostic` en la respuesta (éxito y error)
4. Nunca loguear secrets en los diagnósticos
5. Manejar TODAS las excepciones y devolver `IntegrationResponse.forError()` en lugar de propagar
6. Use `IntegrationTemplateRequestPolicy.READ` para GETs, `WRITE` para POST/PUT/DELETE

> Para crear un nuevo plugin completo, usa la skill **appian-plugin-creator**.
> Para configurar el entorno, usa la skill **appian-plugin-setup**.

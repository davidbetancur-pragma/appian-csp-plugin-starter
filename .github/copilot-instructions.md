# Appian Plugin Development Workspace

## Instrucciones para GitHub Copilot

Este workspace es un proyecto de desarrollo de **Appian Connected System Plugins**.

### Skills disponibles — invócalas automáticamente

Cuando el usuario pida cualquiera de las siguientes acciones, **carga y sigue la skill correspondiente sin que el usuario la mencione explícitamente**:

#### appian-plugin-creator
Invoca esta skill automáticamente cuando el usuario:
- Pida crear un nuevo plugin, connected system o integration template para Appian
- Pida agregar una operación/integración al plugin existente
- Pregunte sobre la estructura del plugin, `appian-plugin.xml`, `SimpleConnectedSystemTemplate` o `SimpleIntegrationTemplate`
- Pida scaffolding de un nuevo CSP (Connected System Plugin)
- Pregunte cómo registrar clases en el descriptor del plugin
- Pregunta sobre propiedades de configuración, `textProperty`, `masked`, `isRequired`, etc.

#### appian-plugin-setup
Invoca esta skill automáticamente cuando el usuario:
- Pida configurar el entorno de desarrollo para Appian
- Tenga errores de build: `mvn not found`, `JAVA_HOME not set`, dependencias no resueltas
- Pida instalar Java, Maven o configurar el Maven Wrapper
- Pida verificar que el entorno está listo para compilar
- Tenga errores con las versiones del SDK de Appian

### Contexto del proyecto

- **SDK Versiones**: `connected-systems-core:1.10.0`, `connected-systems-client:1.4.0`
- **Java**: 17+
- **Appian**: 26.3
- **Build**: Maven Wrapper (`.\mvnw.cmd clean package`)
- **Output**: JAR que se despliega en `<APPIAN_HOME>/_admin/plugins/`
- **Paquete base**: `com.example.appian.templates`

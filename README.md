# Example Appian Connected System Plugin (v26.3)

Plugin de ejemplo para Appian 26.3 que demuestra cómo crear un Connected System con Integration Templates.

## Estructura del Proyecto

```
├── pom.xml                                          # Configuración Maven
├── src/
│   └── main/
│       ├── java/com/example/appian/templates/
│       │   ├── ExampleConnectedSystemTemplate.java  # Connected System (configuración de conexión)
│       │   ├── ExampleGetDataIntegrationTemplate.java   # Integration READ (GET)
│       │   └── ExampleSendDataIntegrationTemplate.java  # Integration WRITE (POST)
│       └── resources/
│           └── appian-plugin.xml                    # Descriptor del plugin
```

## Requisitos

- **Java 17** o superior
- **Maven 3.8+**
- **Appian 26.3**

## Compilar el Plugin

```bash
mvn clean package
```

El archivo JAR resultante estará en `target/example-connected-system-plugin-1.0.0.jar`.

## Desplegar en Appian

1. Compila el plugin con `mvn clean package`
2. Copia el JAR generado al directorio `<APPIAN_HOME>/_admin/plugins/` de tu instancia de Appian
3. Reinicia el servicio de Appian (o espera a que detecte el plugin automáticamente)
4. En Appian Designer, crea un nuevo **Connected System** y selecciona **"Example Connected System"**

## Componentes del Plugin

### Connected System Template
- **ExampleConnectedSystemTemplate**: Define la configuración de conexión (API URL y API Key)
- Los valores se configuran una vez y se comparten con todas las integraciones

### Integration Templates
- **Example - Get Data** (READ): Realiza solicitudes GET al endpoint configurado
- **Example - Send Data** (WRITE): Realiza solicitudes POST con un cuerpo JSON al endpoint configurado

## Personalización

Para adaptar este plugin a tus necesidades:

1. Actualiza el `groupId` y `artifactId` en `pom.xml`
2. Cambia el paquete Java (`com.example.appian`) por el de tu organización
3. Actualiza las claves en `appian-plugin.xml`
4. Modifica los templates de Connected System e Integration según tu caso de uso

## Referencia

- [Appian Plugin Development](https://docs.appian.com/suite/help/latest/Plugin_Development.html)
- [Connected System Plugin SDK](https://docs.appian.com/suite/help/latest/Connected_System_Plugin_SDK.html)
- [Ejemplos oficiales](https://github.com/appian/integration-sdk-examples)

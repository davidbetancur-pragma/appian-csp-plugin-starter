---
applyTo: 'src/main/resources/appian-plugin.xml'
---

# Convenciones — appian-plugin.xml

Este archivo es el descriptor del Appian Connected System Plugin.

## Reglas del descriptor

1. El atributo `key` del `<appian-plugin>` debe ser único globalmente — usa formato reverse-domain: `com.empresa.pluginname`
2. El atributo `key` de `<connected-system-template>` debe coincidir con el `name` en `@TemplateId` de la clase Java
3. El atributo `key` de cada `<integration-template>` debe coincidir con el `name` en `@TemplateId` de la clase Java correspondiente
4. El atributo `class` debe ser el nombre completamente calificado de la clase Java
5. Cada `<integration-template>` debe estar **anidado** dentro de su `<connected-system-template>`
6. El `application-version min` para Appian 26.3 es `"26.3"`

## Estructura mínima

```xml
<appian-plugin name="Display Name" key="com.company.pluginkey">
  <plugin-info>
    <description>...</description>
    <vendor name="..." url="..."/>
    <version>1.0.0.0</version>
    <application-version min="26.3"/>
  </plugin-info>
  <connected-system-template key="CsKey" name="Display" class="com.pkg.CsTemplate">
    <integration-template key="IntKey" name="Display" class="com.pkg.IntTemplate"/>
  </connected-system-template>
</appian-plugin>
```

> Para generar este archivo desde cero usa la skill **appian-plugin-creator**.

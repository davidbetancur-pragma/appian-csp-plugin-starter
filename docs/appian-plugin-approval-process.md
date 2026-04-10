# Proceso de Aprobación de Plugins en Appian

## El problema de fondo: "Cloud Approved"

En el AppMarket de Appian, los plugins publicados tienen el badge **"Cloud Approved"**. Este badge indica que Appian firmó digitalmente el JAR. Sin esa firma, el plugin **no puede instalarse en Appian Cloud** mediante la UI del Admin Console.

---

## Las 2 rutas de aprobación

### Ruta A — Plugin interno/corporativo (para uso en tu empresa)

```
Tú builds el JAR
    ↓
Envías el JAR a tu Account Manager de Appian
    ↓
Appian hace revisión de seguridad del código
    ↓
Appian firma el JAR digitalmente
    ↓
Te devuelven el JAR firmado para instalarlo en tu Cloud tenant
```

| Campo | Detalle |
|---|---|
| **Tiempo estimado** | 2–4 semanas |
| **Requisito** | Ser cliente Appian con contrato activo |
| **Contacto** | appian-plugins@appian.com o tu Account Manager |

---

### Ruta B — Plugin público en el AppMarket

```
Eres Appian Technology Partner registrado
    ↓
Desarrollas el plugin siguiendo los Plug-in Development Guidelines
    ↓
Envías el código fuente + JAR a Appian
    ↓
Revisión de seguridad (OWASP, dependencias, código)
    ↓
Revisión funcional y de UX
    ↓
Appian publica el plugin en el AppMarket con badge "Cloud Approved"
```

| Campo | Detalle |
|---|---|
| **Tiempo estimado** | 4–8 semanas |
| **Requisito** | Ser Appian Technology Partner registrado |
| **Registro** | https://appian.com/partners/technology.html |
| **Contacto** | partners@appian.com |

---

## Qué revisa Appian en el código

| Criterio | Detalle |
|---|---|
| **Seguridad** | Sin vulnerabilidades OWASP Top 10, sin code injection |
| **Dependencias** | Sin librerías con CVEs críticos conocidos |
| **Credenciales** | Todos los campos sensibles con `masked(true)` |
| **Diagnósticos** | Que no se expongan secrets en los logs de diagnóstico |
| **Compatibilidad** | Compatible con la versión mínima declarada en `appian-plugin.xml` |
| **Licencias** | Dependencias con licencias compatibles (Apache 2.0, MIT, etc.) |

---

## Diferencia entre on-premise y Cloud

| Entorno | Instalación | Requiere aprobación |
|---|---|---|
| **On-premise** | Copia directa a `<APPIAN_HOME>/_admin/plugins/` | No |
| **Cloud (tenant)** | Solo vía UI del Admin Console | Sí — JAR debe estar firmado por Appian |

---

## Recomendación para Pragma

Como **Pragma es partner certificado de Appian**, la ruta más rápida para desplegar un plugin en un tenant Cloud es:

1. Contactar al **Account Manager de Appian** asignado a Pragma
2. Solicitar la **firma del JAR** para el tenant de desarrollo interno
3. Mientras se gestiona la aprobación, la lógica del plugin puede validarse con **tests unitarios locales** que invocan la API real sin necesitar el runtime de Appian

---

## Referencias

- AppMarket: https://community.appian.com/b/appmarket
- Technology Partners: https://appian.com/partners/technology.html
- Plugin Development Guidelines: https://docs.appian.com/suite/help/latest/Plugin_Development.html

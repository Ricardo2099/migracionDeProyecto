# Changelog

Los cambios se registran de forma incremental. Esta etapa prepara la estructura y el empaquetado Maven; no migra todavía el código `javax.*` ni los Managed Beans.

## [Unreleased]

### Añadido

- `pom.xml` raíz para empaquetar el proyecto como WAR y compilar con `--release 17`.
- Dependencia `jakarta.jakartaee-web-api` 10 con alcance `provided`, dirigida a GlassFish 7.1.1 / Jakarta EE 10. Este agregado suministra las APIs de Faces, CDI, Servlet y JSTL del Web Profile.
- APIs JSF 2.3 y Servlet 4.0.1 `javax` con alcance `provided`, solo como puente temporal para compilar las fuentes aún no migradas.
- Driver PostgreSQL 42.7.15 en tiempo de ejecución, en sustitución del JAR 9.1 incluido en los artefactos generados.
- `.gitignore` para salidas Maven/Ant, WARs y configuración privada/local.
- `src/test/java` como ubicación estándar preparada para pruebas; todavía no hay pruebas automatizadas.

### Cambiado

- Fuentes Java movidas de `proyectoUII/src/java` a `src/main/java`.
- Vistas, plantillas y recursos web movidos de `proyectoUII/web` a `src/main/webapp`.
- Los artefactos generados y la configuración privada de NetBeans se excluyen del control de versiones; sus copias locales se conservan.

### Decisiones de plataforma

- Objetivo seleccionado: Eclipse GlassFish 7.1.1, Jakarta EE 10 (Jakarta Faces 4.0), compatible oficialmente con Java 17.
- GlassFish 8 no se selecciona para este objetivo porque requiere JDK 21 o superior.

### Pendiente

- Migrar imports, descriptores, Facelets y Managed Beans de `javax.*` a `jakarta.*`/CDI.
- Verificar despliegue y regresión funcional en GlassFish 7.1.1.
- Incorporar pruebas para los flujos de autenticación y mantenimiento de artículos.

### Verificación

- `mvn clean package`: correcto con Maven 3.9.16 sobre JDK 21; Maven compiló las 14 clases con `release 17` y generó `target/proyectoUII.war`.
- Inspección del WAR: incluye las 14 clases y las vistas XHTML; no incluye los JAR JSF antiguos y sí incluye el driver PostgreSQL de runtime.
- La compilación informa avisos de obsolescencia en constructores `Float`, `Long`, `Integer` y `Double` de `AccesoDatos`; el código no se modificó en esta etapa.
- No hay pruebas automatizadas y no se validó el despliegue en GlassFish.

## Revisión de dependencias Jakarta

- Se mantiene Jakarta EE Web Profile 10 (`jakarta.jakartaee-web-api:10.0.0`, `provided`): GlassFish 7.1.1 implementa Jakarta EE 10 y soporta JDK 17; el Web Profile evita declarar por separado APIs ya incluidas como Faces 4.0, CDI y JSTL.
- Se mantienen temporalmente las APIs `javax.faces:javax.faces-api:2.3` y `javax.servlet:javax.servlet-api:4.0.1` como `provided`, porque el código existente aún importa esos namespaces. No se empaquetan y deberán eliminarse al migrar esos imports.
- Se mantiene pgJDBC `42.7.15` en `runtime`; el proyecto no declara dependencias JSTL, Facelets ni bibliotecas de componentes adicionales, porque las APIs necesarias las suministra el servidor.
- La revisión no modifica lógica ni código Java.

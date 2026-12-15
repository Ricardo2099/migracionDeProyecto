# Proyecto UII

Aplicación web heredada de catálogo y venta de software, desarrollada originalmente con JavaServer Faces (JSF), Facelets y PostgreSQL.

## Objetivo de modernización

Actualizar el proyecto para compilar con Java 17 y ejecutarse sobre **Eclipse GlassFish 7.1.1 / Jakarta EE 10**, que incluye Jakarta Faces 4.0 y es compatible con Java 17. GlassFish 8 requiere JDK 21 o superior, por lo que no es el objetivo de esta migración.

Referencias de compatibilidad: [descargas de Eclipse GlassFish](https://projects.eclipse.org/projects/ee4j.glassfish/downloads) y [GlassFish 7](https://glassfish.org/download_gf7.html).

> **Estado: en proceso de modernización.** La estructura Maven y la compilación con Java 17 están preparadas, pero las fuentes todavía usan `javax.*` y Managed Beans antiguos. El WAR de esta etapa no se considera desplegable en GlassFish hasta completar la migración de namespaces y vistas.

## Funcionalidades originales identificadas

- Inicio de sesión con separación entre administrador y cliente.
- Consulta pública del catálogo de artículos.
- Alta y modificación de artículos por el administrador.
- Baja lógica de artículos, sin borrado físico.
- Presentación condicional de las acciones administrativas según la sesión.

El registro de clientes y las compras aparecen parcialmente representados, pero no se confirmó un flujo completo de servidor. Consulta los detalles y riesgos en [docs/diagnostico.md](docs/diagnostico.md).

## Tecnologías detectadas en la versión heredada

- Java configurado con `source` y `target` 1.6.
- JSF 2.0 y JSTL 1.1 referenciados por la configuración de NetBeans.
- Facelets y páginas XHTML.
- APIs Java EE con paquetes `javax.*`.
- JDBC manual y PostgreSQL; los artefactos generados incluyen un driver PostgreSQL 9.1, sustituido en Maven por pgJDBC 42.7.15.
- Proyecto web NetBeans basado en Ant, configurado originalmente para Tomcat.
- JAR de JSF/JSTL presentes en artefactos generados; sus versiones exactas quedan pendientes de verificación.

La configuración Maven de destino usa Jakarta EE Web Profile 10 (`jakarta.jakartaee-web-api:10.0.0`), que incluye las APIs de Jakarta Faces 4.0, CDI 4.0, Servlet 6.0 y JSTL 3.0 como dependencias `provided`. GlassFish 7.1.1 implementa Jakarta EE 10 y soporta JDK 17. Las APIs `javax` declaradas temporalmente en el POM solo mantienen la compilación del código aún no migrado y no se incluyen en el WAR.

## Estructura principal

- `src/main/java`: clases Java.
- `src/main/webapp`: vistas, plantillas, estilos y recursos web.
- `src/test/java`: ubicación preparada para pruebas; todavía no contiene pruebas.
- `proyectoUII/nbproject` y `proyectoUII/build.xml`: configuración NetBeans/Ant original, conservada como referencia.
- `script`: scripts de creación y carga de datos PostgreSQL.
- `VP` e `imagenes`: diagramas y recursos gráficos del proyecto original.
- `pom.xml`: empaquetado WAR Maven con nivel de lenguaje Java 17.

## Compilación y despliegue

Compilación del WAR: `mvn clean package`. Esta configuración usa Jakarta EE Web Profile 10 con alcance `provided`, para que el servidor suministre las APIs modernas. Conserva temporalmente las APIs JSF/Servlet `javax` también como `provided` solo para compilar las fuentes actuales; por ello, el resultado aún no es ejecutable en GlassFish 7.1.1 hasta migrar el código y las vistas.

No se han verificado todavía los flujos en un servidor GlassFish ni la conexión a una base PostgreSQL.

Para el diagnóstico detallado de compatibilidad, riesgos y componentes por actualizar, consulta [docs/diagnostico.md](docs/diagnostico.md).

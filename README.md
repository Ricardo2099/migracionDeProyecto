# Proyecto UII

Aplicación web heredada de catálogo y venta de software, desarrollada originalmente con JavaServer Faces (JSF), Facelets y PostgreSQL.

## Objetivo de modernización

Actualizar el proyecto para compilar con Java 17 y ejecutarse en Jakarta Faces 3.0 o superior sobre una versión de GlassFish compatible con Java 17, preservando el comportamiento original que pueda verificarse. La versión exacta del servidor y de las dependencias destino está pendiente de selección y validación.

> **Estado: en proceso de modernización.** Este repositorio todavía contiene la versión heredada; no se ha migrado ni validado para Java 17, Jakarta Faces o GlassFish.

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
- JDBC manual y PostgreSQL; el artefacto generado incluye un driver PostgreSQL 9.1.
- Proyecto web NetBeans basado en Ant, configurado originalmente para Tomcat.
- JAR de JSF/JSTL presentes en artefactos generados; sus versiones exactas quedan pendientes de verificación.

## Estructura principal

- `proyectoUII/src/java`: clases Java.
- `proyectoUII/web`: vistas, plantillas, estilos y recursos web.
- `proyectoUII/nbproject` y `proyectoUII/build.xml`: configuración NetBeans/Ant.
- `script`: scripts de creación y carga de datos PostgreSQL.
- `VP` e `imagenes`: diagramas y recursos gráficos del proyecto original.

## Compilación y despliegue

Las instrucciones reproducibles para compilar y desplegar en Java 17/GlassFish están **pendientes**: el proyecto todavía usa la configuración antigua de NetBeans/Ant y Tomcat. No se afirma que la aplicación actual compile o funcione en el servidor objetivo.

Para el diagnóstico detallado de compatibilidad, riesgos y componentes por actualizar, consulta [docs/diagnostico.md](docs/diagnostico.md).

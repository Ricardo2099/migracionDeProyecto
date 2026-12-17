# Auditoría final del repositorio

**Fecha:** 2026-12-16  
**Alcance:** estado Git, fuentes, configuración Maven/Jakarta, WAR, pruebas, documentación, rutas HTTP y credenciales/artefactos rastreados.

## Conclusión ejecutiva

La migración está **compilable y desplegable** en Eclipse GlassFish 7.1.1 con Java 17. `mvn clean test` pasó con 10 pruebas y el WAR se generó y desplegó. Las vistas de inicio y catálogo responden HTTP 200.

No se declara completada la validación funcional de extremo a extremo: el catálogo muestra que no pudo consultar los datos y el log de GlassFish registra rechazo de autenticación de PostgreSQL. Los flujos de login y CRUD, así como la prueba de integración real, permanecen pendientes. Además, siguen versionadas credenciales de desarrollo y la historia Git conserva binarios generados que ya no están en el árbol actual.

## Matriz de los criterios solicitados

| # | Criterio | Resultado | Evidencia y límites |
|---|---|---|---|
| 1 | Java 17 | **Aprobado** | `pom.xml` fija `maven.compiler.release=17`; la auditoría ejecutó Maven 3.9.16 sobre JDK 17.0.16 y compiló con `release 17`. |
| 2 | Jakarta Faces 3.0 o superior | **Aprobado** | `jakarta.jakartaee-web-api:10.0.0` corresponde a Jakarta EE 10, que proporciona Jakarta Faces 4.0. El WAR se desplegó en GlassFish 7.1.1. |
| 3 | Dependencias compatibles con GlassFish/Java 17 | **Aprobado con alcance acotado** | El árbol Maven confirma Jakarta EE Web API 10 `provided`, pgJDBC 42.7.15 `runtime` y JUnit 5.11.4 `test`. El WAR no empaqueta JSF/JSTL antiguos. El despliegue fue aceptado por GlassFish; PostgreSQL no autentica, por lo que la integración de datos no está aprobada. |
| 4 | Managed Beans migrados a CDI | **Aprobado por inspección** | Los cuatro beans usan `@Named` con `@RequestScoped`, `@ViewScoped` o `@SessionScoped`; no se hallaron `@ManagedBean` en fuentes activas. `WEB-INF/beans.xml` declara CDI 4.0 y descubrimiento `annotated`. |
| 5 | XHTML y configuraciones Jakarta | **Parcialmente aprobado** | `web.xml` usa Servlet 6.0, `jakarta.faces.webapp.FacesServlet` y los mappings esperados. Las rutas `/faces/index.xhtml` y `/faces/consultarCatalogo.xhtml` respondieron HTTP 200. El parser XML usado en auditoría no resolvió entidades XHTML externas en `index.xhtml` y `consultarCatalogo_1.xhtml`; el resultado no demuestra por sí solo un error Facelets, pues la ruta activa respondió 200. Sigue presente `META-INF/context.xml`, un descriptor específico de Tomcat que debe revisarse por ser GlassFish el destino. |
| 6 | Funcionalidades originales presentes | **Presentes en código; runtime pendiente** | Hay código para login/logout, catálogo público, alta/modificación/baja lógica y filtro de administrador. No se validaron credenciales, operaciones CRUD ni autorización por HTTP debido al fallo de acceso a PostgreSQL. Registro y compra siguen parciales/no confirmados. |
| 7 | Filtrado y paginación | **Aprobado en pruebas unitarias; no integrado** | Las pruebas con datos en memoria cubren coincidencias, resultados vacíos, límites, reinicio del índice y páginas 3+1. La página del catálogo desplegada muestra error al consultar PostgreSQL; no se pudo validar búsqueda/paginación con datos reales en el navegador. |
| 8 | Pruebas unitarias e integración | **Parcialmente aprobado** | Hay pruebas JUnit y `AccesoDatosIT`, de solo lectura y optativa. Las unitarias sí se ejecutaron; la integración real no. Ejecutar el perfil sin confirmación omitió `AccesoDatosIT` por su salvaguarda. |
| 9 | `mvn clean test` | **Aprobado** | Ejecutado durante esta auditoría con JDK 17.0.16: 10 pruebas, 0 fallidas, 0 errores, 0 omitidas. |
| 10 | Empaquetado WAR | **Aprobado** | `mvn package` generó `target/proyectoUII.war`; contiene las 14 clases de aplicación, el driver PostgreSQL y `checker-qual`, pero no JSF/JSTL antiguos. GlassFish informó `Application deployed with name proyectoUII`. |
| 11 | README y CHANGELOG | **Aprobado con límites documentados** | Ambos describen versiones, comandos, estado del despliegue y pendientes. El despliegue no debe confundirse con una regresión funcional o con acceso a datos exitosos. |
| 12 | Sin contraseñas, temporales, bibliotecas antiguas ni builds subidos | **No aprobado completamente** | El árbol actual no rastrea `.class`, WAR o JAR, y `.gitignore` cubre `target`, `build`, `dist`, `.class` y `.war`. Sin embargo, existen credenciales de conexión y credenciales semilla en archivos rastreados; la historia conserva el build/WAR/JAR originales; y hay dos archivos con sufijo de respaldo `~` bajo `VP/`. |

## Hallazgos y correcciones recomendadas

### Prioridad alta: credenciales dentro del repositorio

- `src/main/java/modelo/AccesoDatos.java` contiene usuario y contraseña JDBC en texto claro y una URL fija. `script/creacion.sql` incluye la contraseña del rol; `script/llenado.sql` contiene cuentas semilla con contraseñas en texto claro.
- La respuesta HTTP del catálogo mostró el mensaje de error de consulta. `server.log` registra que PostgreSQL rechazó la autenticación para el usuario JDBC.
- **Recomendación:** tratar esas credenciales como expuestas, rotarlas en cualquier instancia que no sea puramente desechable y mover la configuración fuera del código antes de un despliegue real. Las contraseñas semilla deben permanecer limitadas a una base local desechable. El cambio de valores debe hacerse coordinadamente en aplicación y scripts.
- No se modificaron credenciales ni historial en esta auditoría. Borrar una literal en un commit nuevo no la elimina de los commits anteriores.

### Prioridad alta: integración PostgreSQL pendiente

- La consulta HTTP al catálogo respondió 200, pero mostró el error de acceso a datos; `server.log` confirma fallo de autenticación. No hay evidencia de que login, catálogo poblado o CRUD funcionen.
- `AccesoDatosIT` es una prueba de integración optativa, pero no se ejecutó contra una base aislada. El comando requiere confirmación explícita y la URL de `AccesoDatos` sigue fija a `localhost/tiendasw`.
- **Recomendación:** preparar un clúster/base de pruebas aislados, alinear el rol con la configuración JDBC y ejecutar la prueba Failsafe. Después probar login, catálogo y CRUD con datos descartables. No activar la integración mientras esa URL pueda apuntar a datos reales.

### Prioridad alta antes de producción: SQL y ciclo de vida JDBC

- `AccesoDatos` y las clases de modelo construyen SQL mediante concatenación y `Statement`; `Usuario` y `Cliente` comparan contraseñas en texto claro. Esto es deuda técnica de seguridad heredada que la migración no resolvió.
- La compilación también informa constructores boxed obsoletos y métodos unchecked en `AccesoDatos`; no bloquean el build Java 17, pero deben revisarse antes de futuras versiones del JDK.
- **Recomendación:** planificar una tarea separada para usar consultas parametrizadas, gestión de conexión segura y almacenamiento apropiado de contraseñas. No se modificó lógica de producción durante esta auditoría.

### Prioridad media: binarios en la historia Git

- El árbol actual no contiene las bibliotecas JSF/JSTL viejas, el WAR Ant ni archivos `.class`; fueron retirados en el commit `e76db2c`.
- La historia todavía contiene esos artefactos desde `c1b037b`, incluidos `jsf-api.jar`, `jsf-impl.jar`, `jstl.jar`, `standard.jar`, el driver PostgreSQL antiguo, clases compiladas y `proyectoUII.war`.
- **Recomendación:** si la política exige que nunca hayan estado en Git, acordar con los colaboradores una limpieza de historia coordinada. No reescribir el historial automáticamente. Para el árbol futuro, valorar añadir `*.jar` a `.gitignore` si no se versionarán JAR manuales.

### Prioridad media: configuración y vistas heredadas

- `src/main/webapp/META-INF/context.xml` aún contiene configuración de contexto Tomcat; no es necesaria para el despliegue observado en GlassFish.
- `consultarCatalogo_1.xhtml` es una variante no usada por la navegación localizada y conserva contenido XHTML heredado. El parseo XML genérico falló al resolver una entidad declarada en el DTD; la página activa y el catálogo sí respondieron HTTP 200.
- `VP/proyecto JSF UII.vpp~3` y `VP/proyecto JSF UII.vpp~4` parecen respaldos/versiones del archivo de diseño y están actualmente rastreados.
- **Recomendación:** confirmar si el descriptor Tomcat, la vista alternativa y los archivos `~` son necesarios. Retirarlos solo tras confirmar que no forman parte del entregable requerido.

### Pendiente de verificación funcional

- El estado HTTP 200 prueba respuesta del servidor, no que todos los componentes se comporten correctamente.
- **Recomendación:** una vez establecida la conexión PostgreSQL, comprobar la respuesta visual del catálogo, filtros/páginas desde navegador, login correcto/incorrecto y operaciones administrativas para cada rol. Registrar resultados observados en `docs/pruebas.md`.

## Estado de Git e historial

- Rama actual: `dev`, alineada con `origin/dev` en `fdd2d25` (`completo README y documentacion del proyecto`).
- El historial contiene commits incrementales desde `c1b037b` hasta el commit actual; se observan etapas separadas de Maven, Jakarta, CDI, vistas, regresión, paginación, pruebas y documentación.
- Antes de crear este informe, el árbol de trabajo y el índice estaban limpios. La ejecución de Maven solo produjo archivos ignorados bajo `target/`.
- No se hicieron cambios de código ni commits como parte de esta auditoría. El único archivo nuevo solicitado es `docs/auditoria-final.md`.

## Verificaciones ejecutadas

- `mvn clean test` con Java 17.0.16: **BUILD SUCCESS**, 10 pruebas aprobadas.
- `mvn package` con Java 17.0.16: **BUILD SUCCESS**, WAR creado.
- `mvn dependency:tree`: confirmó Jakarta EE Web API 10.0.0 `provided`, pgJDBC 42.7.15 `runtime` y JUnit 5.11.4 `test`.
- Inspección del WAR: no contiene JAR JSF/JSTL legacy.
- `GET /proyectoUII/faces/index.xhtml`: HTTP 200.
- `GET /proyectoUII/faces/consultarCatalogo.xhtml`: HTTP 200, con el mensaje visible de error de consulta PostgreSQL.
- Inspección de fuentes activas: sin `@ManagedBean`, imports `javax.faces`/`javax.servlet` ni namespaces Java EE antiguos de JSF/JSTL.
- Revisión de Git en ramas visibles: binarios del proyecto Ant presentes en historia, retirados del árbol actual en `e76db2c`.

## Dictamen

La migración de namespaces, configuración Maven, empaquetado y despliegue del WAR están comprobados. **No se debe marcar la aplicación como funcionalmente terminada** hasta resolver la autenticación PostgreSQL y ejecutar pruebas de integración/HTTP para login, catálogo con datos, autorización y CRUD. La condición “sin contraseñas en Git” tampoco se cumple mientras las credenciales de desarrollo sigan en los archivos actuales y en la historia.

# Changelog

Los cambios se registran de forma incremental por etapa de modernización.

## [Unreleased]

### Revisión final de documentación

- Reescrito `README.md` para documentar requisitos, configuración real de Java/Maven/GlassFish/PostgreSQL, scripts, conexión JDBC, pruebas, compilación, despliegue, funciones y limitaciones.
- Reorganizado `docs/diagnostico.md` para separar arquitectura original de estado migrado y pendientes actuales.
- Actualizado `docs/pruebas.md` para registrar las 10 pruebas unitarias, la integración optativa no ejecutada, las pruebas funcionales pendientes, el rechazo previo de autenticación local y el despliegue exitoso del WAR en GlassFish 7.1.1. Se aclara que desplegar no equivale a verificar HTTP ni base de datos.
- Los pasos de PostgreSQL describen una base/clúster aislado; las credenciales de conexión permanecen en código y deben configurarse localmente sin usar valores de producción.

### Despliegue local

- El WAR se desplegó correctamente en GlassFish 7.1.1. Como 8080 estaba ocupado por otro proceso Java, se utilizó el dominio `catalogoPruebas` con HTTP 8081 y administración 4849.
- La respuesta de `asadmin` confirmó `Application deployed with name proyectoUII`. La carga de páginas en navegador, los flujos funcionales y PostgreSQL siguen pendientes de verificación.

### Pruebas automatizadas

- Añadidos JUnit Jupiter 5.11.4, Surefire 3.5.4 y pruebas unitarias en `src/test/java` para los validadores, el filtrado/paginación del catálogo y validaciones de operaciones de `Articulo` que no requieren conexión.
- Añadida `AccesoDatosIT`, prueba Failsafe de solo lectura que valida el catálogo seed y solo puede habilitarse con la confirmación explícita `-Dtiendasw.it.confirm=isolated-local`. El perfil `integration-tests` documenta el flujo aislado sin conectar a la base por defecto.
- `mvn clean test`: 10 pruebas aprobadas; 0 fallidas, 0 errores, 0 omitidas. La prueba de integración con PostgreSQL y cualquier prueba HTTP/GlassFish quedan pendientes; no se ejecutaron contra una base real.
- Documentados instalación y ejecución de la base aislada, resultados reales y límites en `docs/pruebas.md`.

### Filtrado y paginación del catálogo

- Incorporados en `consultarCatalogo.xhtml` un campo de búsqueda por clave, nombre, marca, tipo o descripción; acciones de buscar/limpiar; mensaje para resultados vacíos; y controles anterior/siguiente.
- Actualizado `ConsultaArticulos` a ámbito de vista CDI/JSF para conservar el filtro y la página entre postbacks. Filtra sin distinguir mayúsculas, muestra hasta tres artículos por página y vuelve a la primera al cambiar el filtro.
- Se mantiene la consulta existente `Articulo.buscarTodos()`, no se modifica la base de datos ni se añaden dependencias. El catálogo permanece fuera del filtro administrativo.
- `mvn clean package` correcto. Pruebas directas con artículos en memoria confirmaron coincidencias, ausencia de coincidencias, paginación de 3+1, límites y reinicio del índice; la ausencia del catálogo en los mappings del filtro se verificó estáticamente. El despliegue y la prueba HTTP con GlassFish siguen pendientes.
- Añadidos estos casos a `docs/pruebas.md`.

### Verificación de funcionalidades originales

- Añadido `docs/pruebas.md` con los nueve casos solicitados, procedimientos y resultados realmente observados. Login, catálogo, operaciones CRUD y autorización quedan pendientes de integración; la conexión PostgreSQL local falló por rechazo de autenticación y no se realizaron escrituras.
- Ejecutados `mvn clean package` y comprobaciones directas de los validadores de nombre, contraseña y fecha; el empaquetado y los casos directos descritos en el informe fueron satisfactorios.
- Corregida la validación del nombre vacío en `Articulo.insertar()`, permitida la existencia cero y rechazada la existencia negativa en `Articulo.modificar()`, corregida la condición del rango de baja lógica y eliminada la suma accidental de un día a la fecha al modificar.
- Corregida en `script/llenado.sql` la clave de cliente a `opp026`, para que coincida con el usuario semilla y la clave foránea.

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

## Migración de namespaces Jakarta

### Cambiado

- Migrados los imports Java EE de `javax.faces` y `javax.servlet` a `jakarta.faces` y `jakarta.servlet`.
- Sustituidos los `@ManagedBean` y ámbitos JSF retirados en Faces 4 por `@Named` y ámbitos CDI `@RequestScoped`/`@SessionScoped`, conservando los nombres EL existentes.
- `LoginJB` ahora inyecta el bean CDI de sesión `Identificado` y conserva el atributo de sesión con el mismo nombre que utiliza el filtro.
- Actualizados `web.xml` a Servlet 6.0/Jakarta EE 10 y los namespaces Facelets/JSTL a `jakarta.faces.*` y `jakarta.tags.core`.
- Eliminadas del POM las APIs transitorias JSF 2.3 y Servlet 4.0.1 de `javax`; las APIs de Jakarta son suministradas por Jakarta EE Web Profile 10 con alcance `provided`.
- Habilitada la serialización del estado de `Articulo` y `Usuario` requerido por los beans CDI de sesión; las referencias JDBC se marcan transitorias.

### Verificación

- `mvn clean package`: correcto; se compilaron las 14 clases con `release 17` y se generó el WAR.
- Búsqueda en fuentes Java y web: sin imports `javax.faces`/`javax.servlet`, anotaciones `@ManagedBean` ni namespaces Java EE antiguos de JSF/JSTL.
- El WAR no empaqueta APIs de Jakarta/Java EE con alcance `provided`; conserva el driver PostgreSQL de runtime.
- Permanecen avisos preexistentes de obsolescencia y operaciones unchecked en `AccesoDatos`. El despliegue y las pruebas funcionales en GlassFish siguen pendientes.

## Descubrimiento de beans CDI

- Añadido `WEB-INF/beans.xml` con CDI 4.0 y `bean-discovery-mode="annotated"` para hacer explícito el descubrimiento de los beans anotados.
- Confirmados los nombres EL existentes y los ámbitos: `oLogin` y `oConsArticulos` con `@RequestScoped`; `oEdicion` y `oIdentificado` con `@SessionScoped`.
- `LoginJB` mantiene la inyección CDI de `Identificado`; la actualización del usuario autenticado y la invalidación de sesión al cerrar sesión se conservan.
- `mvn clean package` valida compilación y empaquetado. El descubrimiento en ejecución y los flujos de login/logout requieren despliegue de integración en GlassFish, pendiente.

## Configuración de vistas y acceso web

- Conservados los mappings `/faces/*` y la página de bienvenida `faces/index.xhtml`; añadido `*.xhtml` para que las vistas también se procesen por FacesServlet al solicitarse directamente.
- Registrado `FiltroAcceso` únicamente para las dos rutas de `articuloEdicion.xhtml`. Ahora exige una sesión con usuario administrador y redirige al inicio si no se cumple.
- Añadida una comprobación de administrador en `EdicionArticulo.almacena()` para proteger las escrituras aunque se invoque la acción fuera del flujo normal de la vista. El catálogo no está sujeto al filtro.
- Corregidas en `consultarCatalogo_2.xhtml` las referencias de navegación `usuarioEdicion` y propiedad `cveArticulo`, que no correspondían a una vista/propiedad existente.
- Confirmado que no existe `faces-config.xml`; no se necesitó crear uno. Todas las vistas conservan sus formularios, tablas, botones y plantillas, con namespaces Jakarta.
- `mvn clean package` correcto; `web.xml` parsea como XML. No se validó todavía el comportamiento mediante despliegue en GlassFish.

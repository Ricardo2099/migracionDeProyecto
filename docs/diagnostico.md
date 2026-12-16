# Diagnóstico del proyecto legado

## Alcance y estado revisado

Este diagnóstico describe el contenido existente en el repositorio antes de iniciar la modernización. No se ejecutó una migración funcional ni se validó el despliegue en un servidor. Después del diagnóstico inicial, la compilación Maven se verificó con `mvn clean package`; el detalle está en «Actualización: decisión y preparación Maven».

El proyecto fuente principal es `proyectoUII`, una aplicación web NetBeans/Ant. El repositorio también contiene scripts SQL, diagramas e imágenes de diseño y presentación, además de salidas de compilación y un WAR versionados.

## Arquitectura original

La aplicación separa de forma básica:

- **Presentación:** páginas XHTML con JSF/Facelets y plantillas compartidas en `proyectoUII/web/WEB-INF/facelets/templates/`.
- **Control:** beans JSF en `modelo.jbs`, validadores JSF en `modelo.validadores` y un filtro servlet en `modelo.filtro`.
- **Modelo y persistencia:** clases Java bajo `modelo`; `AccesoDatos` abre conexiones JDBC directamente y construye consultas SQL.
- **Base de datos:** PostgreSQL, según el driver, la URL de conexión y los scripts del repositorio.

No se observó una capa de servicios, JPA, un `DataSource` administrado por el servidor ni un descriptor `persistence.xml`. El acceso a datos se realiza con JDBC y objetos `Statement`.

### Clases Java

- `AccesoDatos` centraliza conexiones, consultas y comandos JDBC. Mantiene URL, usuario y contraseña en el código; las consultas y actualizaciones se concatenan como texto SQL.
- `Articulo` representa el producto principal y contiene operaciones de búsqueda, alta, modificación y baja lógica. El catálogo consulta artículos con `bajaLogica = 0`.
- `Usuario` y `Cliente` autentican tipos distintos de usuario y contienen operaciones de persistencia.
- `Venta` y `Direccion` representan parte del modelo de venta/dirección, pero no se encontró una implementación de persistencia de ventas que complete el flujo de compra.
- `ConsultaArticulos`, `EdicionArticulo`, `Identificado` y `LoginJB` son los beans de interfaz identificados.

### Beans, validadores y filtro

Los cuatro beans usan `javax.faces.bean.ManagedBean`:

- `ConsultaArticulos`: `RequestScoped`.
- `LoginJB`: `RequestScoped`.
- `EdicionArticulo`: `SessionScoped`.
- `Identificado`: `SessionScoped`.

El login prueba primero la identidad de cliente y luego la de administrador. El estado se conserva en sesión. El bean de edición conserva operación y artículo en ámbito de sesión.

Los validadores personalizados son `ValidarFechaSalida`, `ValidarUsuarioNombre` y `ValidarUsuarioPsswd`; implementan la API antigua `javax.faces.validator.Validator`.

`FiltroAcceso` implementa `javax.servlet.Filter` y revisa un atributo de sesión, pero `web.xml` no declara el filtro ni su mapeo. Por tanto, el filtro no aporta protección mientras no se registre. En las vistas, las opciones administrativas se ocultan mediante condiciones `rendered`/JSTL; no se identificó un control de autorización central registrado para las rutas.

### Vistas y plantillas

Las páginas principales son `index.xhtml`, `login.xhtml`, `consultarCatalogo.xhtml`, `articuloEdicion.xhtml` y `registrarCliente.xhtml`. El menú enlaza a `index`, `login` y `consultarCatalogo`.

El catálogo principal presenta productos sin requerir autenticación y muestra controles de edición para administradores autenticados. Las operaciones de alta, modificación y baja lógica se encaminan a `EdicionArticulo`. Los archivos `consultarCatalogo_1.xhtml` y `consultarCatalogo_2.xhtml` parecen variantes/prototipos: contienen otra estructura y otros nombres de navegación. Su propósito y vigencia quedan pendientes de confirmar.

Las plantillas Facelets incluyen encabezado, menú, pie, contenido lateral y dos diseños base (`plantilla.xhtml` y `plantillaIndex.xhtml`). Las vistas usan namespaces antiguos de JSF/Facelets y JSTL (`java.sun.com`) y mezclan expresiones `#{...}` con `${...}`.

También existen JavaScript para validación de registro, disponibilidad/cantidad y una interfaz de pago. No se encontraron referencias a esos scripts en las páginas XHTML fuente revisadas. No se confirma que dichos flujos se ejecuten en la aplicación desplegada.

La página de registro contiene campos de formulario no enlazados a un bean de registro y navega a `clienteRegistrado`; no se encontró una vista con ese nombre. El método `Cliente.insertar` presenta una construcción SQL inconsistente (cantidad/formato de valores respecto de las columnas declaradas), pendiente de verificar contra PostgreSQL. El botón de compra de la vista principal no tiene acción JSF asociada. En consecuencia, registro de clientes y compra no se consideran flujos de servidor confirmados.

### Descriptores y configuración web

- Existe `proyectoUII/web/WEB-INF/web.xml`, versión Servlet 3.0 con namespaces Java EE antiguos. Declara `javax.faces.webapp.FacesServlet`, la etapa `Development`, mapeo `/faces/*`, sesión de 30 minutos y bienvenida `faces/index.xhtml`.
- No se encontró `faces-config.xml`.
- Existe `proyectoUII/web/META-INF/context.xml` con contexto de estilo Tomcat; su utilidad en el despliegue GlassFish deberá revisarse.

### Dependencias observadas

La configuración de NetBeans referencia bibliotecas identificadas como `jsf20`, `jstl11` y `PostgreSQLDriver`. Los artefactos generados contienen `jsf-api.jar`, `jsf-impl.jar`, `jstl.jar`, `standard.jar` y `postgresql-9.1-901.jdbc4.jar`.

El driver PostgreSQL indica versión 9.1. La versión exacta de JSF/JSTL contenida en los JAR generados no se confirmó mediante metadatos de artefacto. Tampoco hay un manifiesto de dependencias moderno (por ejemplo, Maven o Gradle) que permita resolver y fijar las versiones de forma reproducible. Los JAR JSF incluidos en `build`/WAR pueden duplicar APIs que también provea el servidor de aplicaciones.

## Configuración original de NetBeans y Ant

`nbproject/project.properties` configura `javac.source=1.6` y `javac.target=1.6`, la plataforma web `1.6-web`, `j2ee.server.type=Tomcat` y dependencias de NetBeans. El proyecto usa Ant y `nbproject/build-impl.xml`; no se encontró `pom.xml` ni `build.gradle`.

La configuración referencia un classpath de API Java EE 6 “endorsed” y opciones de compilación/despliegue automático de NetBeans. La versión de NetBeans y la versión real del JDK con que se generaron los binarios no están declaradas en los archivos revisados.

## Base de datos

Los scripts `script/creacion.sql` y `script/llenado.sql` definen y pueblan tablas para artículos, usuarios, clientes, ventas y direcciones, con claves foráneas. El SQL emplea tipos y sintaxis específicos de PostgreSQL. La creación de usuario y concesión de permisos requiere privilegios en el motor.

La configuración JDBC está fija en `AccesoDatos`. El script de datos contiene usuarios de prueba con contraseñas en texto claro; sus valores no se reproducen aquí. La codificación declarada para la base aparece en un comentario y algunos textos del script muestran caracteres mal decodificados. El motor y la codificación usados en el entorno original quedan pendientes de verificar.

## Funcionalidades originales identificadas

| Funcionalidad | Evidencia y estado |
|---|---|
| Inicio de sesión | Implementado en `LoginJB` mediante `Usuario`/`Cliente` y datos del esquema. La clasificación admin/cliente se basa en `tipo`; las contraseñas se comparan como texto claro. |
| Consulta pública del catálogo | Implementada por `ConsultaArticulos` y `Articulo.buscarTodos`; excluye artículos con baja lógica. |
| Alta de artículos | La vista permite al administrador seleccionar la operación y `EdicionArticulo` llama a `Articulo.insertar`. No se verificó el flujo ejecutándolo. |
| Modificación de artículos | La vista y los métodos de edición existen. `Articulo.modificar` altera la fecha recibida sumándole un día; es un comportamiento que debe verificarse antes de preservarlo o cambiarlo. |
| Baja lógica de artículos | `Articulo.eliminar` actualiza `bajaLogica`; no borra físicamente el registro. |
| Restricción a administradores | La interfaz oculta acciones mediante el estado de sesión. El filtro que podría reforzar el control no está registrado; no se confirma autorización efectiva en el servidor ante solicitudes directas. |
| Registro de clientes y compra | Hay vistas/modelos/scripts parciales, pero no se encontró un flujo completo de servidor verificable. No se consideran funcionalidades confirmadas. |

## Problemas de compatibilidad y riesgos

1. **Java:** el proyecto configura source/target 1.6, incompatible con el objetivo de compilar con `--release 17`. El código usa APIs y patrones antiguos; algunos constructores de envoltorios y `finalize()` pueden generar avisos de obsolescencia en JDK moderno.
2. **Jakarta EE:** los imports `javax.faces.*` y `javax.servlet.*`, las anotaciones `@ManagedBean` y referencias de `web.xml` deben migrarse a las APIs `jakarta.*` y al modelo CDI adecuado.
3. **Servidor:** la configuración está orientada a Tomcat y contiene un descriptor de contexto Tomcat. El despliegue en GlassFish y la versión compatible con Java 17 no están configurados ni verificados.
4. **Bibliotecas:** las dependencias se resuelven desde bibliotecas locales de NetBeans y JAR incluidos en artefactos generados. No hay un mecanismo reproducible de resolución de dependencias; los JAR JSF podrían entrar en conflicto con los suministrados por GlassFish.
5. **Autorización:** la protección está mayormente en la presentación y el filtro no está mapeado. La migración no debe asumir que ocultar controles equivale a autorización de servidor.
6. **Persistencia y seguridad:** SQL concatenado, `Statement`, credenciales de conexión en código y contraseñas de usuarios en texto claro aumentan el riesgo de inyección y exposición. Se requiere decisión de alcance antes de cambiar estos comportamientos.
7. **Flujos incompletos/variantes:** registro y compra parecen parciales; hay páginas de catálogo duplicadas. Es necesario determinar qué archivos representan el comportamiento actualmente usado antes de eliminarlos o consolidarlos.
8. **Artefactos versionados:** `proyectoUII/build` contiene `.class`, copias de recursos y JAR; `proyectoUII/dist` contiene `proyectoUII.war`. Están versionados y podrían no corresponder al código fuente actual. Deben tratarse como salidas generadas hasta comprobar su procedencia.
9. **Pruebas y documentación:** no se encontraron fuentes de pruebas ni README previo. No se ejecutó la compilación original ni se probó la aplicación contra una base de datos.

## Componentes que requieren actualización

- `nbproject/project.properties`, configuración del proyecto NetBeans/Ant y classpath de compilación.
- Todos los imports `javax.*`, los cuatro managed beans, validadores y filtro.
- `web.xml`, referencias a Faces Servlet y namespaces de las vistas/plantillas.
- Estrategia de bibliotecas JSF/JSTL y driver JDBC, evitando empaquetar implementaciones que ya proporcione el servidor.
- Configuración de acceso a PostgreSQL y despliegue de GlassFish.
- Pruebas de las operaciones de artículos, sesión, roles, validación y renderizado de vistas.
- Artefactos generados versionados, tras decidir si se conservan como referencia o se excluyen del flujo fuente.

## Secuencia recomendada de migración

1. Confirmar el comportamiento de referencia en las pantallas y flujos realmente utilizados; identificar la versión de GlassFish/JDK/Jakarta Faces objetivo y el estado de la base de datos.
2. Definir dependencias y empaquetado reproducibles; retirar del classpath las APIs redundantes del servidor.
3. Actualizar compilación a Java 17 y migrar imports/descriptores a Jakarta.
4. Reemplazar `@ManagedBean` por CDI, definir ámbitos y unificar el manejo de identidad/sesión.
5. Revisar y registrar el control de acceso del lado servidor; configurar Facelets, validadores y vistas para la versión destino.
6. Verificar JDBC, driver, SQL y configuración externa sin cambiar silenciosamente el comportamiento funcional.
7. Ejecutar pruebas de regresión de login, catálogo público y CRUD lógico del artículo; documentar separadamente cualquier flujo parcial.

## Actualización: decisión y preparación Maven

Para el objetivo Java 17 se selecciona **Eclipse GlassFish 7.1.1 / Jakarta EE 10**, que implementa Jakarta Faces 4.0 y declara compatibilidad con Java 17. GlassFish 8 requiere JDK 21 o superior y, por tanto, no es adecuado para esta versión de Java. Referencias: [descargas de Eclipse GlassFish](https://projects.eclipse.org/projects/ee4j.glassfish/downloads) y [GlassFish 7](https://glassfish.org/download_gf7.html).

El `pom.xml` usa Jakarta EE Web Profile 10 (`jakarta.jakartaee-web-api:10.0.0`) como `provided`. Según el árbol de dependencias resuelto, incluye Faces 4.0.1, CDI 4.0.1, Servlet 6.0.0 y JSTL 3.0.0, además de otras APIs del perfil. No se declaran dependencias JSTL/Facelets separadas porque el servidor proporciona esas APIs.

Como el código fuente aún importa `javax.*`, se conservan JSF 2.3 y Servlet 4.0.1 `javax` con alcance `provided`, solo para compilar durante la transición. No se empaquetan en el WAR y no ofrecen compatibilidad de ejecución con GlassFish 7.1.1; deben retirarse cuando las referencias `javax` se migren a Jakarta.

El driver PostgreSQL 9.1 presente en los artefactos generados se sustituye en Maven por pgJDBC 42.7.15, compatible con Java 8 o posterior. Los JAR JSF/JSTL antiguos encontrados bajo `proyectoUII/build` no se trasladan a la aplicación Maven. Las versiones exactas de esos JAR históricos siguen sin confirmarse.

Los fuentes Java, vistas y recursos web fueron movidos sin eliminarse a las rutas estándar. La configuración Ant/NetBeans original y sus artefactos locales se conservan en `proyectoUII`; los outputs `build`/`dist` y la configuración privada se excluyen del control de versiones mediante `.gitignore`.

`mvn clean package` terminó correctamente con Maven 3.9.16 ejecutado sobre JDK 21, usando `--release 17`. El WAR contiene las 14 clases, las vistas y recursos web, no incluye JAR JSF antiguos y sí incluye el driver PostgreSQL de runtime. La compilación informa avisos de obsolescencia por constructores de wrappers en `AccesoDatos`. No hay pruebas automatizadas; la ejecución y regresión en GlassFish siguen pendientes hasta la etapa de migración de namespaces.

## Actualización: migración de namespaces

Los imports Java EE de `javax.faces` y `javax.servlet` fueron migrados a Jakarta. Los cuatro beans de interfaz usan `jakarta.inject.Named` con ámbitos CDI; `LoginJB` inyecta el bean de sesión `Identificado` y mantiene el mismo nombre de atributo de sesión usado por el filtro. `WEB-INF/beans.xml` declara CDI 4.0 con descubrimiento `annotated`; los beans llevan anotaciones de ámbito que los hacen elegibles para el descubrimiento. Se añadieron `Serializable` a `Articulo` y `Usuario` para soportar el estado de sesión CDI; las conexiones JDBC se excluyen de la serialización. La lógica SQL y las operaciones de artículos no se modificaron.

`web.xml` ahora declara Servlet 6.0 con namespace Jakarta, usa `jakarta.faces.PROJECT_STAGE` y referencia `jakarta.faces.webapp.FacesServlet`. Las páginas y plantillas usan namespaces `jakarta.faces.*` y JSTL `jakarta.tags.core`. Las referencias Java SE no se renombraron.

Se eliminaron las dependencias de compilación transitorias JSF/Servlet `javax`; el código compila contra Jakarta EE Web Profile 10 proporcionado por GlassFish. La construcción final con `mvn clean package` completó con `release 17`. El WAR no incluye APIs proporcionadas por el servidor. No se han ejecutado pruebas funcionales ni despliegue sobre GlassFish; los avisos restantes corresponden a código obsoleto/unchecked preexistente en `AccesoDatos`.

## Actualización: vistas y restricciones web

`web.xml` conserva el mapping `/faces/*` y añade `*.xhtml` al FacesServlet para procesar rutas directas. No existe `faces-config.xml`. Las vistas y plantillas continúan con namespaces Jakarta Faces/JSTL y conservan sus componentes principales.

`FiltroAcceso` está registrado únicamente en las rutas de edición del artículo, tanto con prefijo `/faces` como mediante la extensión `.xhtml`. Comprueba que la sesión contiene `Identificado` con rol administrador y redirige a la página de inicio en caso contrario. El catálogo público no tiene filtro. Además, `EdicionArticulo.almacena()` comprueba el rol antes de ejecutar las escrituras. La variante `consultarCatalogo_2.xhtml` tenía una navegación y una propiedad de bean inexistentes; ambas referencias se corrigieron para usar `articuloEdicion` y `claveArticulo`.

La comprobación de `mvn clean package` y el parseo XML de `web.xml` concluyeron correctamente. El despliegue, las rutas efectivas y los flujos autorizados requieren validación en GlassFish.

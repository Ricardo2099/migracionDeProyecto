# Diagnóstico y estado de modernización

## Alcance

Este documento conserva el diagnóstico de la aplicación heredada y registra qué cambió durante la modernización. El análisis estático del código no equivale a una prueba de despliegue. Los resultados ejecutados y pendientes se detallan en [pruebas.md](pruebas.md).

## Arquitectura original

El proyecto original `proyectoUII` era una aplicación web NetBeans/Ant configurada para Tomcat. `nbproject/project.properties` establecía Java source/target 1.6 y referenciaba JSF 2.0, JSTL 1.1 y un driver PostgreSQL histórico 9.1 presente en artefactos generados.

La arquitectura se componía de:

- **Presentación:** vistas XHTML con JSF/Facelets y plantillas.
- **Control:** managed beans JSF, validadores JSF y un filtro Servlet.
- **Modelo/persistencia:** clases Java con JDBC manual en `AccesoDatos`; el acceso ejecutaba SQL mediante `Statement`.
- **Base de datos:** PostgreSQL, con DDL y datos semilla en `script/creacion.sql` y `script/llenado.sql`.

No se encontró JPA, `persistence.xml`, una capa de servicios o un `DataSource` administrado por el servidor. La conexión JDBC estaba fijada en el código.

### Funciones y estado encontrado

- **Confirmadas por código:** inicio de sesión separado por tipo de usuario, consulta pública de catálogo, alta/modificación de artículos y baja lógica.
- **Parciales/no confirmadas:** registro completo de cliente y compra; existen vistas/modelos, pero no se identificó un flujo de servidor completo.
- **Acceso original:** algunas acciones se ocultaban en la vista según sesión/rol. El filtro original no estaba registrado en `web.xml`.
- **Datos:** `Articulo.buscarTodos()` selecciona artículos sin baja lógica. Los scripts crean las tablas de artículos, usuarios, clientes, ventas y direcciones.

### Riesgos técnicos originales

1. Java 6 y APIs Java EE con namespace `javax.*` no eran el objetivo adecuado para Java 17 y Jakarta EE.
2. Los JAR JSF/JSTL empaquetados en artefactos podían duplicar bibliotecas del servidor.
3. La aplicación usaba SQL concatenado, credenciales JDBC fijas y contraseñas de usuarios en texto claro.
4. El proyecto no tenía pruebas automatizadas.
5. Registro/compra y algunas vistas duplicadas necesitaban verificación antes de considerarse funcionalidad.

## Estado actual del proyecto

### Plataforma y compilación

- Proyecto Maven con empaquetado WAR y `maven.compiler.release=17`.
- Objetivo de ejecución: GlassFish 7.1.1 / Jakarta EE 10. `jakarta.jakartaee-web-api:10.0.0` tiene alcance `provided`; pgJDBC 42.7.15 está en runtime.
- El proyecto compila contra Jakarta Faces/CDI/Servlet proporcionados por Jakarta EE 10. No incluye las APIs proporcionadas en el WAR.
- El código fuente, las vistas y los recursos web están en `src/main/java` y `src/main/webapp`. La configuración NetBeans/Ant original se conserva bajo `proyectoUII`.

### Componentes migrados

- Los imports de Faces y Servlet usan `jakarta.*`; los beans usan `@Named` con CDI.
- `WEB-INF/beans.xml` permite descubrimiento de beans anotados.
- `ConsultaArticulos` usa `@ViewScoped` para conservar búsqueda y página en postbacks. El catálogo filtra por clave, nombre, marca, tipo o descripción y presenta tres resultados por página.
- `web.xml` declara Servlet 6.0 y `jakarta.faces.webapp.FacesServlet`. No existe `faces-config.xml`.
- `FiltroAcceso` está mapeado a las dos rutas de edición de artículos y exige administrador. El catálogo no está en esos mappings. `EdicionArticulo.almacena()` también comprueba el rol antes de realizar operaciones.
- La capa JDBC conserva la conexión fija a `jdbc:postgresql://localhost/tiendasw`; no se implementó externalización de credenciales ni `DataSource`.

### Pruebas y ejecución

Hay pruebas JUnit Jupiter para los validadores, el filtrado/paginación y validaciones de artículos que no requieren conexión. En la última ejecución documentada de `mvn clean test`, pasaron 10 pruebas. `AccesoDatosIT` es una prueba Failsafe optativa y de solo lectura; exige confirmación explícita y una base local aislada preparada. El WAR se desplegó correctamente en GlassFish 7.1.1, en un dominio local configurado para los puertos 8081 (HTTP) y 4849 (administración), porque 8080 estaba ocupado. La navegación del usuario, renderizado y la integración con PostgreSQL todavía no se han confirmado.

En un intento local anterior, PostgreSQL rechazó las credenciales JDBC configuradas. No se aplicaron scripts ni se escribieron datos en esa verificación. Por tanto, el estado actual no demuestra que PostgreSQL vaya a fallar en otra instancia correctamente configurada.

## Riesgos y pendientes

- **Despliegue:** el WAR se desplegó en GlassFish 7.1.1 con JDK 17. Falta confirmar renderizado, navegación y funcionamiento por HTTP; en el primer intento, otro proceso Java ocupaba 8080.
- **Base de datos:** la URL/usuario/contraseña JDBC están en `AccesoDatos`; no son parámetros externos. Configurar y validar PostgreSQL en una instancia aislada antes de iniciar la aplicación.
- **Persistencia/seguridad:** SQL concatenado con `Statement`, credenciales de conexión en código, contraseñas en texto claro y uso de `finalize()` requieren una etapa posterior de endurecimiento; no se cambiaron como parte de la migración funcional.
- **Avisos de compilación:** `AccesoDatos` aún provoca advertencias por APIs obsoletas, constructores boxed y operaciones unchecked.
- **Flujos parciales:** registro de clientes y compras no se han completado ni probado.
- **Integración:** sin prueba real de HTTP/GlassFish, autenticación, CRUD en PostgreSQL o autorización desplegada, esas funciones no deben declararse verificadas de extremo a extremo.

## Fuentes de configuración

- `pom.xml`: Java 17, dependencias, versiones de plugins y perfiles Maven.
- `src/main/java/modelo/AccesoDatos.java`: URL y credenciales JDBC actuales.
- `src/main/webapp/WEB-INF/web.xml`: FacesServlet, página de inicio y rutas del filtro.
- `script/creacion.sql`: tablas, rol y permisos.
- `script/llenado.sql`: artículos y usuarios semilla.
- `src/test/java`: pruebas unitarias y de integración optativa.

# Proyecto UII

Aplicación web heredada para consultar un catálogo de artículos de software y mantener artículos mediante una interfaz JSF. El proyecto está en proceso de modernización desde Java EE/JSF y Ant hacia Java 17, Jakarta EE y Maven.

## Objetivo y estado

El objetivo es preservar las funciones confirmadas del sistema y ejecutarlo sobre una plataforma Jakarta EE compatible con Java 17. El destino configurado es **Eclipse GlassFish 7.1.1 / Jakarta EE 10**, que incluye Jakarta Faces 4 y CDI. El código compila con `--release 17`.

La compilación Maven y las pruebas unitarias descritas abajo se han ejecutado. El WAR se desplegó correctamente en GlassFish 7.1.1; todavía falta confirmar en el navegador el renderizado y los flujos funcionales, y la integración real con PostgreSQL sigue pendiente. No se debe considerar que la aplicación ha sido probada de extremo a extremo.

## Funcionalidades

### Funciones existentes

- Inicio/cierre de sesión con tipos de usuario cliente y administrador.
- Consulta pública del catálogo.
- Alta, modificación y baja lógica de artículos para administradores.
- Restricción de las rutas de edición mediante un filtro y comprobación del rol antes de guardar.

El registro completo de clientes y el flujo de compra aparecen parciales y no se consideran verificados.

### Catálogo

El catálogo permite filtrar por clave, nombre, marca, tipo o descripción, sin distinguir mayúsculas/minúsculas. Presenta hasta **3 artículos por página**, controles anterior/siguiente y un mensaje cuando no hay coincidencias. Cambiar el filtro reinicia la paginación. Utiliza el método existente `Articulo.buscarTodos()` y no requiere cambios de esquema.

## Tecnologías y versiones

| Componente | Configuración |
|---|---|
| Java | 17 (`maven.compiler.release`) |
| Maven | El proyecto se ha compilado con Maven 3.9.16 |
| Empaquetado | WAR |
| Plataforma objetivo | Jakarta EE Web Profile 10 (`jakarta.jakartaee-web-api` 10.0.0, `provided`) |
| Faces / CDI / Servlet | Jakarta Faces 4, CDI 4 y Servlet 6, suministrados por el servidor Jakarta EE |
| Servidor objetivo | Eclipse GlassFish 7.1.1 |
| Driver PostgreSQL | pgJDBC 42.7.15 (`runtime`) |
| Pruebas | JUnit Jupiter 5.11.4, Surefire 3.5.4 y Failsafe 3.5.4 para la integración optativa |

Las versiones de Faces/CDI/Servlet corresponden a las APIs declaradas por la plataforma Jakarta EE 10; las APIs `provided` no se empaquetan en el WAR.

## Requisitos previos

Para compilar y ejecutar las pruebas unitarias:

- JDK 17.
- Maven 3.9.x o compatible.

Para desplegar y conectar a datos:

- Eclipse GlassFish 7.1.1 instalado y configurado para ejecutarse con JDK 17.
- [PostgreSQL](https://www.postgresql.org/download/) local preparado con una base aislada para esta aplicación.
- `psql` y `createdb` disponibles en `PATH`, o sus rutas completas.

GlassFish 7.1.1 se instaló y el WAR se desplegó en un dominio local. No se ha validado una instancia funcional de PostgreSQL ni la aplicación de extremo a extremo.

## Instalar y seleccionar Java 17

Instala un JDK 17, por ejemplo [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=17), y configura la terminal de PowerShell. Ajusta la ruta a la instalación real:

```powershell
$env:JAVA_HOME = 'C:\ruta\a\jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
```

La salida debe indicar Java 17. Maven utiliza el Java que aparece en `mvn -version`; confirma que también reporte Java 17:

```powershell
mvn -version
```

Aunque Maven compila con `release 17`, conviene ejecutar tanto GlassFish como Maven con Java 17 para reproducir el entorno objetivo.

## Instalar Maven

Instala [Apache Maven](https://maven.apache.org/download.cgi) 3.9.x y añade su directorio `bin` al `PATH`, o usa la instalación de Maven disponible en la máquina. Comprueba la instalación:

```powershell
mvn -version
```

Desde PowerShell, ejecuta los comandos siguientes en la raíz del repositorio (la carpeta que contiene `pom.xml`).

## Configuración de PostgreSQL

### Esquema y datos de prueba

`script/creacion.sql` presupone que la base de datos ya existe. Crea las tablas, el rol de base de datos esperado por la aplicación y sus permisos. `script/llenado.sql` carga el catálogo y usuarios semilla. Los scripts no son migraciones idempotentes: ejecútalos solo una vez en una **base y un clúster local aislados y vacíos**, nunca en producción ni sobre datos que quieras conservar.

En un clúster de pruebas dedicado, crea la base y aplica ambos scripts desde la raíz del repositorio:

```powershell
createdb -U postgres tiendasw
psql -U postgres -d tiendasw -f .\script\creacion.sql
psql -U postgres -d tiendasw -f .\script\llenado.sql
```

`postgres` es el ejemplo del administrador local de PostgreSQL; reemplázalo si tu instalación usa otro rol. `script/creacion.sql` crea un rol con nombre y contraseña codificados en el propio script. Si ese rol ya existe en el clúster, el script puede fallar; por eso se recomienda un clúster aislado y dedicado.

Los usuarios de aplicación sembrados están en texto claro en `script/llenado.sql` y son únicamente datos de prueba. Consulta el archivo local para conocerlos; no reutilices esas credenciales en producción.

### Conexión de la aplicación

La conexión **no está externalizada** a variables de entorno ni a un archivo de configuración. [AccesoDatos.java](src/main/java/modelo/AccesoDatos.java) fija actualmente la URL `jdbc:postgresql://localhost/tiendasw` (puerto PostgreSQL predeterminado), el usuario y la contraseña. Estos valores deben coincidir con el rol/base local creados por el script. Si tu instalación requiere otros valores, cambia `AccesoDatos.java` y el SQL de creación de rol de manera coordinada, y recompila. No pongas credenciales de producción en el repositorio.

## Compilación y pruebas

Compilar y empaquetar el WAR:

```powershell
mvn clean package
```

Ejecutar las pruebas unitarias (no necesitan GlassFish ni PostgreSQL):

```powershell
mvn clean test
```

Resultado registrado para el código actual: **10 pruebas, 0 fallidas, 0 errores y 0 omitidas**. Las pruebas cubren reglas de validadores, filtrado/paginación y algunas validaciones de artículos previas al acceso a datos.

La prueba Failsafe de acceso a datos es optativa, de solo lectura y solo debe apuntarse a una base de pruebas aislada ya cargada con ambos scripts. Requiere confirmación explícita:

```powershell
mvn -Pintegration-tests verify -Dtiendasw.it.confirm=isolated-local
```

Sin la propiedad, `AccesoDatosIT` se omite y no conecta. La prueba real contra una base aislada aún está pendiente. No uses la opción de confirmación si la URL/credenciales siguen apuntando a una base real o con información que no sea descartable.

## Configurar y ejecutar GlassFish

Instala [Eclipse GlassFish 7.1.1](https://glassfish.org/download_gf7.html) y configura el runtime del servidor para JDK 17. Según la instalación, GlassFish puede tener su propio ajuste `AS_JAVA`; cambiar `JAVA_HOME` en la terminal no necesariamente cambia el runtime ya configurado. Define `GLASSFISH_HOME` con la ruta real de instalación y configura Java 17 en la terminal:

```powershell
$env:JAVA_HOME = 'C:\ruta\a\jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$env:GLASSFISH_HOME = 'C:\ruta\a\glassfish7'
```

En el entorno usado para la prueba, el puerto 8080 estaba ocupado. Se creó una vez un dominio de pruebas con los puertos HTTP 8081 y administración 4849. Si aún no existe, créalo desde PowerShell:

```powershell
& "$env:GLASSFISH_HOME\bin\asadmin.bat" create-domain --adminport 4849 --instanceport 8081 catalogoPruebas
```

Inicia ese dominio, construye y despliega desde la raíz del proyecto:

```powershell
mvn clean package
& "$env:GLASSFISH_HOME\bin\asadmin.bat" start-domain catalogoPruebas
& "$env:GLASSFISH_HOME\bin\asadmin.bat" --port 4849 deploy --force=true .\target\proyectoUII.war
```

El despliegue realizado devolvió `Application deployed with name proyectoUII`. En este dominio, las rutas son:

- Inicio: `http://localhost:8081/proyectoUII/faces/index.xhtml`
- Catálogo público: `http://localhost:8081/proyectoUII/faces/consultarCatalogo.xhtml`

El despliegue del WAR terminó correctamente, pero aún no se ha confirmado el renderizado de estas páginas en el navegador. Para detener el dominio:

```powershell
& "$env:GLASSFISH_HOME\bin\asadmin.bat" stop-domain catalogoPruebas
```

Si el dominio ya existe, no repitas `create-domain`; usa los comandos de inicio y despliegue. Si falla el arranque, revisa `glassfish/domains/catalogoPruebas/logs/server.log` y confirma que los puertos elegidos sigan disponibles.

## Estructura del proyecto

- `src/main/java`: modelo, beans CDI, filtro y validadores.
- `src/main/webapp`: vistas XHTML, plantillas Facelets, CSS, imágenes y `WEB-INF/web.xml`.
- `src/test/java`: pruebas JUnit y prueba de integración optativa.
- `script`: DDL y datos semilla de PostgreSQL.
- `docs`: diagnóstico y registro de pruebas.
- `proyectoUII`: configuración original NetBeans/Ant y archivos históricos conservados.
- `pom.xml`: configuración Maven para compilar con Java 17 y producir un WAR.

## Consideraciones y problemas conocidos

- El WAR se desplegó en GlassFish 7.1.1; las pruebas HTTP, el renderizado y los flujos de aplicación todavía no se han confirmado.
- La autenticación local de PostgreSQL probada anteriormente rechazó las credenciales de la aplicación; acceso a datos e integración permanecen pendientes.
- La URL y las credenciales JDBC están fijas en código; hay que reemplazarlas/configurarlas de forma segura antes de un despliegue real.
- `AccesoDatos` concatena SQL y utiliza `Statement`; hay riesgos de inyección y el acceso a datos no usa `DataSource` administrado.
- La compilación muestra avisos de API obsoleta y tipos unchecked en `AccesoDatos`.
- La tabla/código de registro de clientes y el flujo de compra no están completos o verificados.
- `docs/diagnostico.md` describe primero la arquitectura original y después el estado migrado; `docs/pruebas.md` distingue resultados automatizados de validaciones de integración pendientes.

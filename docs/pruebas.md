# Verificación de funcionalidades originales

## Alcance y entorno

Se revisaron las clases de acceso a datos, artículos, usuarios, beans, filtro y validadores. Las pruebas que requieren ejecución web o consultas reales no se consideran aprobadas por inspección estática.

El proyecto apunta a PostgreSQL en `jdbc:postgresql://localhost/tiendasw` con el usuario `usrtiendasw`. En este entorno, PostgreSQL respondió rechazando la autenticación para esas credenciales; por ello no se pudieron ejecutar consultas de login ni de catálogo, ni realizar escrituras. No se modificó la base de datos local. Tampoco se verificó un despliegue en GlassFish.

Los scripts incluyen estas credenciales de prueba: administrador `admin` / `123456` y cliente `opp026` / `123456`. Deben probarse después de crear/preparar la base `tiendasw`, aplicar `script/creacion.sql` y `script/llenado.sql`, y configurar un servidor GlassFish compatible.

## Casos

| Caso de prueba | Procedimiento y resultado real | Estado | Observaciones |
|---|---|---|---|
| 1. Consulta pública del catálogo | Se confirmó en `web.xml` que el filtro no se asigna a la vista del catálogo. No se pudo cargar la página ni consultar artículos porque la base de datos rechazó la autenticación. | Pendiente | Requiere desplegar en GlassFish con PostgreSQL preparado y credenciales correctas. |
| 2. Inicio de sesión con credenciales válidas | El seed define `admin` / `123456` y `opp026` / `123456`. No se pudo comprobar el login: la conexión falla antes de ejecutar la consulta. | Pendiente | La corrección del seed alinea `cliente.clave` (`opp026`) con la fila correspondiente de `usuario`; falta aplicarlo y probarlo en una base accesible. |
| 3. Credenciales incorrectas no permiten iniciar sesión | No se pudo probar la respuesta de la aplicación porque la conexión falla antes de validar las credenciales. | Pendiente | Repetir con una base preparada, probando tanto credenciales erróneas como las de prueba del seed. |
| 4. Administrador registra artículos | No se ejecutó el formulario ni se insertaron datos; la base de datos no acepta la conexión de la aplicación. La revisión de código confirma que la acción administrativa exige administrador. | Pendiente | Requiere login, despliegue y base de integración. No se realizaron escrituras. |
| 5. Administrador modifica artículos | No se ejecutó la actualización por falta de conexión a la base. Se corrigió que `Articulo.modificar()` guardara la fecha seleccionada sin sumarle un día y que permitiera existencias cero (el seed ya incluye un artículo con cero). | Pendiente | Verificar persistencia de fecha y existencia cero en integración. |
| 6. Administrador realiza baja lógica | No se ejecutó la actualización de baja lógica por falta de conexión a la base. | Pendiente | Verificar que el artículo deja de aparecer en el catálogo, pero permanece en la tabla. |
| 7. Usuario no autenticado no accede a operaciones administrativas | Se confirmó en código que el filtro cubre las rutas de edición y redirige si falta sesión de administrador. No se realizó una petición HTTP real. | Pendiente | Confirmar con GlassFish y probar también una sesión iniciada por usuario no administrador. |
| 8. Validadores | Ejecución directa: nombre `abc123` aceptado y `ab` rechazado; contraseña `abc123` aceptada y `abc` rechazada; fecha recibida como `java.util.Date` aceptada. También se verificó que un nombre de artículo vacío se rechaza antes de intentar acceder a la base. | Aprobado | No sustituye una prueba de ciclo de vida JSF. El validador de fecha recibe un `Date` ya convertido por JSF; la conversión de texto inválido no se probó en una vista desplegada. |
| 9. Conexión PostgreSQL con esquema y scripts originales | Se intentó conectar a la base local con la configuración de `AccesoDatos`; PostgreSQL rechazó la autenticación de `usrtiendasw`. No se aplicaron scripts ni se modificaron datos. | Fallido | El resultado solo describe la configuración local disponible; no determina si el acceso funcionará en un entorno correctamente preparado. Requiere validar rol, contraseña, base y scripts en integración. |

## Verificaciones de compilación

- `mvn clean package`: aprobado; compiló las 14 clases con `release 17` y generó `target/proyectoUII.war`.
- Maven no encontró pruebas automatizadas que ejecutar. La compilación no valida comportamiento de JSF, PostgreSQL ni GlassFish.

## Correcciones realizadas durante la revisión

- `Articulo.insertar()` valida que el nombre no esté vacío, en lugar de comprobar accidentalmente la clave una segunda vez.
- `Articulo.modificar()` permite existencia cero y rechaza valores negativos.
- `Articulo.modificar()` persiste la fecha recibida, sin incrementarla un día, y valida correctamente el rango de baja lógica.
- `script/llenado.sql` usa `opp026` en la fila de cliente, consistente con la fila de usuario y la relación definida en el esquema.

## Pendiente de integración

1. Preparar PostgreSQL con la base y el rol esperados, aplicar los scripts y comprobar las credenciales de conexión.
2. Desplegar el WAR en GlassFish compatible y repetir los nueve casos, incluyendo navegación, mensajes, permisos y operaciones CRUD.
3. Registrar los resultados observados después de completar esas pruebas; no se deben considerar aprobados por la compilación o la inspección estática.

## Filtrado y paginación del catálogo

| Caso de prueba | Procedimiento y resultado real | Estado | Observaciones |
|---|---|---|---|
| Búsqueda por información del artículo | Se probó la coincidencia positiva y negativa por nombre usando artículos de prueba en memoria. La coincidencia ignora mayúsculas/minúsculas; el filtrado admite clave, nombre, marca, tipo y descripción. | Aprobado | No requiere cambiar el esquema. La consulta de artículos reutiliza `Articulo.buscarTodos()`. |
| Paginación y límites | Con cuatro artículos de prueba y tres por página, la primera página devolvió tres y la segunda uno. Se verificó que el botón siguiente queda fuera de límite en la última página y que el anterior queda disponible. | Aprobado | Prueba directa del bean con datos en memoria; no fue una prueba HTTP/JSF en GlassFish. |
| Reinicio al cambiar el filtro | Se cambió el filtro estando en la segunda página y se verificó que el bean vuelve a la primera. | Aprobado | El filtro y la página se mantienen en el ámbito de vista CDI/JSF durante los postbacks. |
| Filtro sin coincidencias | El bean produce cero resultados y cero páginas. En la vista, el mensaje de catálogo vacío se muestra para una lista vacía y los controles solo se renderizan cuando hay resultados. | Aprobado | Estado y límites verificados con lista vacía en memoria; no se comprobó el renderizado en un navegador ni con la base de datos. |
| Catálogo público | Se inspeccionaron los mappings de `FiltroAcceso`: solo contienen las dos rutas de edición de artículos, no el catálogo. | Aprobado | Verificación estática de `web.xml`; no se realizó una petición HTTP real ni un despliegue. |

El empaquetado `mvn clean package` terminó correctamente tras los cambios. La integración completa con PostgreSQL y GlassFish sigue pendiente por las limitaciones indicadas en el entorno de verificación.

## Pruebas automatizadas

Se añadieron JUnit Jupiter 5.11.4 y Maven Surefire 3.5.4. Ejecutar las pruebas unitarias con:

```text
mvn clean test
```

| Clase/caso | Comprobaciones | Resultado |
|---|---|---|
| `ValidarUsuarioNombreTest` | Acepta longitudes límite 3 y 20; rechaza longitudes fuera de rango y caracteres no alfanuméricos, comprobando el resumen del error JSF. | 2 pruebas aprobadas |
| `ValidarUsuarioPsswdTest` | Acepta longitudes límite 6 y 12; rechaza longitudes fuera de rango y caracteres no alfanuméricos, comprobando el resumen del error JSF. | 2 pruebas aprobadas |
| `ValidarFechaSalidaTest` | Acepta una fecha válida ya convertida a `java.util.Date` por JSF. | 1 prueba aprobada |
| `ConsultaArticulosTest` | Busca por nombre, marca y tipo sin distinguir mayúsculas; comprueba cero coincidencias, paginación 3+1, límites y reinicio al cambiar el filtro. | 3 pruebas aprobadas |
| `ArticuloTest` | Comprueba que alta con nombre vacío y modificación con existencia negativa se rechazan antes de abrir una conexión. | 2 pruebas aprobadas |

Resultado real de `mvn clean test`: **10 pruebas, 0 fallidas, 0 errores y 0 omitidas**.

También se ejecutó `mvn -Pintegration-tests verify` sin la propiedad de confirmación: las 10 pruebas unitarias pasaron y `AccesoDatosIT` fue omitida por su guarda explícita, sin intentar conexión a PostgreSQL.

### Integración de acceso a datos

`AccesoDatosIT` es una prueba Failsafe optativa y de solo lectura: consulta el catálogo con `Articulo.buscarTodos()` y comprueba las cuatro claves del seed y la baja lógica. No se ejecuta con `mvn test`. Para evitar usar una base real por accidente, exige confirmación explícita:

```text
mvn -Pintegration-tests verify -Dtiendasw.it.confirm=isolated-local
```

La aplicación tiene conexión fija a `jdbc:postgresql://localhost/tiendasw` con `usrtiendasw` / `usrtiendasw`. Antes de ejecutar la integración:

1. Preparar una instancia local de PostgreSQL aislada para pruebas; no usar la base de producción ni una base con datos reales.
2. Crear la base vacía `tiendasw` en esa instancia.
3. Como administrador de esa instancia, aplicar `script/creacion.sql` y `script/llenado.sql` en ese orden. El primero crea tablas y el rol configurado; el segundo agrega el catálogo semilla esperado por el test.
4. Verificar que la instancia acepta conexiones locales del usuario de prueba y ejecutar el comando Failsafe anterior.

La prueba no ejecuta `INSERT`, `UPDATE` ni `DELETE`. En el entorno de esta ejecución no se lanzó Failsafe contra PostgreSQL: la autenticación local previamente falló y no se autorizó apuntar pruebas a ninguna base existente. Por ello, la integración queda **pendiente**, no aprobada.

### Límites de las pruebas

- `ConsultaArticulosTest` utiliza datos en memoria para aislar las reglas de búsqueda y paginación; no sustituye una prueba HTTP con Jakarta Faces.
- `ValidarFechaSalida` recibe un `Date` después de la conversión de JSF. La conversión de texto de fecha inválido corresponde al convertidor/ciclo de vida de JSF y queda pendiente de una prueba de integración desplegada.
- No se ejecutaron pruebas en GlassFish, ni escrituras contra PostgreSQL.

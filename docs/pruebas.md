# Pruebas y estado de verificación

## Alcance y entorno

Este documento separa las pruebas automatizadas y comprobaciones estáticas de los flujos que requieren PostgreSQL o GlassFish. La compilación de un WAR no demuestra que la aplicación se haya desplegado o que funcione de extremo a extremo.

La aplicación tiene conexión JDBC fija a `jdbc:postgresql://localhost/tiendasw`; los valores de usuario/contraseña también están fijados en `src/main/java/modelo/AccesoDatos.java`. Un intento local anterior recibió rechazo de autenticación. No se aplicaron scripts ni se modificaron datos durante ese intento. El resultado solo describe esa configuración local.

## Pruebas automatizadas

Dependencias y comandos Maven definidos en `pom.xml`: JUnit Jupiter 5.11.4, Surefire 3.5.4 y Failsafe 3.5.4 dentro del perfil `integration-tests`.

Ejecutar pruebas unitarias:

```powershell
mvn clean test
```

Resultado ejecutado con Maven 3.9.16 y JDK 17.0.16: **10 pruebas, 0 fallidas, 0 errores y 0 omitidas**.

| Clase | Comprobaciones | Resultado |
|---|---|---|
| `ValidarUsuarioNombreTest` | Acepta nombres de 3 y 20 caracteres; rechaza longitudes fuera de rango y caracteres no alfanuméricos; comprueba el resumen del mensaje JSF. | 2 aprobadas |
| `ValidarUsuarioPsswdTest` | Acepta contraseñas de 6 y 12 caracteres; rechaza longitudes fuera de rango y caracteres no alfanuméricos; comprueba el resumen del mensaje JSF. | 2 aprobadas |
| `ValidarFechaSalidaTest` | Acepta una fecha válida (`Date`) que ya habría sido convertida por JSF. | 1 aprobada |
| `ConsultaArticulosTest` | Prueba filtro por nombre/marca/tipo sin distinguir mayúsculas, no coincidencias, páginas 3+1, límites y reinicio al cambiar el filtro. Usa artículos en memoria. | 3 aprobadas |
| `ArticuloTest` | Rechaza alta con nombre vacío y modificación con existencia negativa antes de abrir conexión. | 2 aprobadas |

La prueba unitaria de fecha no comprueba el convertidor JSF para texto inválido. `ConsultaArticulosTest` no requiere PostgreSQL y no prueba el renderizado HTTP.

## Integración de acceso a datos

`src/test/java/modelo/AccesoDatosIT.java` consulta el catálogo con `Articulo.buscarTodos()` y comprueba cuatro claves del seed y que no tengan baja lógica. Es de solo lectura y solo se ejecuta en el perfil Failsafe:

```powershell
mvn -Pintegration-tests verify -Dtiendasw.it.confirm=isolated-local
```

La confirmación es una salvaguarda; la URL JDBC de la aplicación sigue fija en el código. Ejecuta este comando únicamente cuando `localhost/tiendasw` sea una base de pruebas aislada y descartable, nunca producción ni una base con datos reales.

Para preparar la base desde la raíz del proyecto:

1. Inicia un clúster PostgreSQL de pruebas dedicado.
2. En PowerShell, asigna a `$pgAdmin` el nombre real de un rol administrador de esa instancia. Por ejemplo, `postgres` solo si existe en tu instalación:
   ```powershell
   $pgAdmin = 'postgres'
   ```
3. Crea una base vacía `tiendasw` con `createdb -U $pgAdmin tiendasw`.
4. Ejecuta `psql -U $pgAdmin -d tiendasw -f .\script\creacion.sql`.
5. Ejecuta `psql -U $pgAdmin -d tiendasw -f .\script\llenado.sql`.
6. Confirma que el rol y la contraseña definidos por el script coinciden con `AccesoDatos.java`, y ejecuta el comando Failsafe.

Los scripts crean tablas y rol y no son idempotentes: no los ejecutes sobre una base existente ni los repitas tras una ejecución parcial sin recrear un clúster/base de pruebas vacíos. `creacion.sql` requiere privilegios para crear roles. No se ha ejecutado la prueba de integración contra una base aislada; queda **pendiente**. En una ejecución previa de `mvn -Pintegration-tests verify` sin confirmación, las 10 pruebas unitarias pasaron y la integración fue omitida sin conexión.

## Regresión funcional solicitada

| Caso | Resultado observado | Estado | Pendiente/observaciones |
|---|---|---|---|
| Catálogo público | En `web.xml`, el filtro no incluye la ruta del catálogo. No se completó una petición web real. | Pendiente | Confirmar en GlassFish y con PostgreSQL preparado. |
| Login con credenciales válidas | Los usuarios semilla están definidos en `script/llenado.sql`; la consulta no se pudo completar por el rechazo local de autenticación. | Pendiente | Probar en la base de integración. |
| Credenciales incorrectas | No se pudo observar la respuesta de login sin conexión a la base. | Pendiente | Probar vía aplicación desplegada. |
| Despliegue del WAR en GlassFish | `asadmin deploy --force=true .\target\proyectoUII.war` respondió `Application deployed with name proyectoUII` en GlassFish 7.1.1. Se usó un dominio con administración en 4849 y HTTP en 8081 porque 8080 estaba ocupado por otro proceso Java. | Aprobado | El comando confirma el despliegue, no el renderizado ni el uso de la aplicación en navegador; esos casos siguen pendientes. |
| Alta de artículo por administrador | No se ejecutó el formulario ni se escribió en base de datos. El bean revisa rol antes de guardar. | Pendiente | Probar en GlassFish con base aislada. |
| Modificación por administrador | No se ejecutó contra PostgreSQL. | Pendiente | Verificar persistencia de los campos, especialmente fecha y existencia cero. |
| Baja lógica por administrador | No se ejecutó contra PostgreSQL. | Pendiente | Confirmar que el registro permanece y se oculta del catálogo. |
| Restricción administrativa | La inspección del código confirma filtro en las rutas de edición y comprobación de rol en la acción de guardado. No se probó con HTTP. | Pendiente | Probar usuario anónimo, cliente y administrador en GlassFish. |
| Validadores | Pruebas directas previas aceptaron `abc123` y fecha `Date`, y rechazaron nombre `ab` y contraseña `abc`. Las pruebas JUnit comprueban además límites y errores de nombre/contraseña. | Aprobado parcialmente | No es una prueba integral del ciclo de vida de JSF. |
| PostgreSQL/esquema | El intento local de conexión recibió rechazo de autenticación; no se aplicaron scripts ni se hicieron escrituras. | Fallido en configuración local | Repetir solo en una instancia aislada correctamente configurada. |

## Filtrado y paginación del catálogo

| Comprobación | Resultado observado | Estado | Observaciones |
|---|---|---|---|
| Filtrado y caso sin coincidencias | Pruebas unitarias con datos en memoria confirmaron coincidencia positiva/negativa y cero resultados/cero páginas. | Aprobado en lógica unitaria | Falta comprobar consulta PostgreSQL y renderizado de la vista. |
| Paginación | Pruebas unitarias confirmaron páginas 3+1 y límites anterior/siguiente. | Aprobado en lógica unitaria | Falta prueba de interacción en navegador/GlassFish. |
| Reinicio al cambiar filtro | La prueba unitaria confirmó que vuelve a la primera página. | Aprobado | No hay prueba HTTP. |
| Catálogo público | Inspección estática de `web.xml` confirmó que las rutas del catálogo no están en los mappings del filtro. | Aprobado estáticamente | Falta petición HTTP anónima. |

## Compilación y límites

- `mvn clean test`: 10 pruebas unitarias aprobadas; genera las clases y ejecuta las pruebas.
- `mvn clean package`: genera el WAR `target/proyectoUII.war`; no prueba despliegue.
- El WAR fue desplegado correctamente en GlassFish 7.1.1; no se ha validado aún el renderizado/flujo HTTP ni una integración satisfactoria con PostgreSQL.
- `AccesoDatos` aún contiene URL/credenciales fijas y SQL concatenado. No se ejecutaron escrituras de integración.

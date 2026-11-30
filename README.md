# Escuela · Spring Boot y procedimientos Oracle

Proyecto para Java 17, Gradle 8.4 o posterior de la rama 8.x instalado, y Oracle 19c o 21c XE. La API utiliza un solo esquema y una sola fuente de datos.

## Arranque en Windows

1. En un esquema de práctica vacío con permisos CREATE SESSION, CREATE TABLE y CREATE PROCEDURE y cuota en el tablespace, abre sql/escuela.sql en SQL Developer. Ejecuta el script completo con F5. Revisa que el paquete y su cuerpo compilen. La carga inicial crea cinco alumnos activos y uno inactivo. Ejecuta el script una sola vez.
2. Desde la carpeta que contiene build.gradle abre PowerShell. Ajusta estos valores al servicio y esquema donde ejecutaste el script.

```powershell
$env:ORACLE_URL = 'jdbc:oracle:thin:@//localhost:1521/XEPDB1'
$env:ORACLE_USER = 'ESCUELA'
$env:ORACLE_PASSWORD = Read-Host 'Contraseña del esquema'
gradle bootRun
```

## Prueba desde otra ventana de PowerShell

```powershell
$url = 'http://localhost:8080/api/alumnos'
Invoke-RestMethod "${url}?pagina=0&tamano=2" | ConvertTo-Json -Depth 4

$alta = @{ matricula = 'MX-901'; nombre = 'Ana Torres' } | ConvertTo-Json
$creado = Invoke-RestMethod $url -Method Post -ContentType 'application/json' -Body $alta
$id = $creado.id

$cambio = @{ nombre = 'Ana Torres Perez' } | ConvertTo-Json
Invoke-RestMethod "$url/$id" -Method Put -ContentType 'application/json' -Body $cambio
Invoke-RestMethod "$url/$id" -Method Delete
Invoke-RestMethod "${url}?pagina=0&tamano=100" | ConvertTo-Json -Depth 4
```

En una instalación recién inicializada, la primera consulta devuelve dos registros, total 5 y totalPaginas 3. Con pagina=2 devuelve uno. Con pagina=3 devuelve contenido vacío y conserva el total. El LEFT JOIN de conteo con pagina permite recuperar el total incluso en esa última consulta. Java descarta la fila con id nulo. Ambas partes leen el mismo estado de Oracle dentro de la sentencia. Solicitudes HTTP consecutivas sí pueden observar cambios concurrentes.

## Errores para probar

- Repite el POST con la misma matrícula. Devuelve 409 incluso después de la baja. La restricción UNIQUE reserva la matrícula y resuelve altas simultáneas.
- Repite el DELETE o intenta cambiar el nombre del alumno dado de baja. Devuelve 404.
- Envía un nombre vacío, un id negativo o tamano=101. Devuelve 400.
- Los errores de persistencia inesperados se registran en el servidor. El cliente recibe 500 con un mensaje genérico.

## Lectura del código

AlumnoController valida el contrato HTTP. AlumnoService abre la transacción y decide qué significa recibir cero filas modificadas. AlumnoRepository declara los tres procedimientos con salida escalar mediante @Procedure. ConsultaAlumnos consume el cursor dentro del bloque JDBC y entrega datos independientes de la conexión. Las escrituras del paquete forman parte de la transacción que controla Spring. El COMMIT del script solo corresponde a la carga de ejemplo.

El endpoint PUT actualiza el nombre, único campo editable. La matrícula es un identificador de negocio inmutable. Para examinar una baja lógica en SQL Developer ejecuta SELECT id, matricula, nombre, activo FROM alumnos ORDER BY id.

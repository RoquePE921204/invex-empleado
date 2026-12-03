# Employee Service

API REST para la gestión de empleados, desarrollada como parte de la evaluación técnica para la posición de Desarrollador Java Senior de INVEX. Permite registrar, consultar, actualizar, eliminar y buscar empleados por nombre.

## 1. Tecnologías y requisitos

- JDK 17 y Apache Maven 3.9.x (recomendado).
- Spring Boot 2.7.18, Spring MVC, Spring Data JPA, Hibernate y Spring Security (HTTP Basic).
- MySQL 8.0 para la ejecución de la aplicación y H2 en memoria para las pruebas.
- Bean Validation, Jackson y Lombok 1.18.46.
- Springdoc OpenAPI 1.8.0 y Swagger UI.
- Spring Boot Actuator, SLF4J y Logback.
- JUnit 5, Mockito, Spring Test y Spring Security Test.
- GitHub Actions para integración continua.

Se requiere acceso a Internet para descargar las dependencias de Maven durante la primera compilación. La versión de Spring Boot se utiliza de acuerdo con el requisito de la evaluación.

Verificar que Maven utiliza Java 17:

```bash
java -version
mvn -version
```

## 2. Instalación y configuración

Clonar el repositorio o descargar el código fuente. Ejecutar los comandos de este documento desde la raíz del proyecto, donde se encuentra `pom.xml`.

### Base de datos

Iniciar una instancia de MySQL 8.0 y ejecutar el siguiente script con un usuario que tenga permisos para crear esquemas:

```sql
CREATE SCHEMA IF NOT EXISTS employees
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;
```

No es necesario crear manualmente la tabla `employees`. Hibernate la crea o actualiza al iniciar la aplicación mediante `spring.jpa.hibernate.ddl-auto=update`.

El usuario utilizado por la aplicación debe contar con permisos de lectura, escritura y creación o modificación de tablas sobre el esquema. No es obligatorio utilizar `root`.

### Variables de entorno

La conexión y la autenticación se configuran en `src/main/resources/application.properties` mediante las siguientes variables:

| Variable | Descripción | Valor |
| --- | --- | --- |
| `DB_URL` | URL JDBC de MySQL | `jdbc:mysql://localhost:3306/employees` (predeterminado) |
| `DB_USERNAME` | Usuario de MySQL | Obligatorio |
| `DB_PASSWORD` | Contraseña de MySQL | Obligatorio |
| `API_USERNAME` | Usuario HTTP Basic de la API | Obligatorio |
| `API_PASSWORD` | Contraseña HTTP Basic de la API | Obligatorio |

Ejemplo en PowerShell 7 (Windows):

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/employees'
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = Read-Host 'MySQL password' -MaskInput
$env:API_USERNAME = Read-Host 'API username'
$env:API_PASSWORD = Read-Host 'API password' -MaskInput
```

Ejemplo en Bash (Linux/macOS):

```bash
export DB_URL='jdbc:mysql://localhost:3306/employees'
export DB_USERNAME='root'
read -r -s -p 'MySQL password: ' DB_PASSWORD
export DB_PASSWORD
printf '\n'
```

El archivo `.env.example` sirve como referencia de configuración. La aplicación no carga automáticamente archivos `.env`; las variables deben estar disponibles en el proceso que ejecuta Java. Las credenciales reales no deben incluirse en el repositorio.

### Ejecución desde STS o Eclipse

1. Importar el proyecto mediante `File > Import > Maven > Existing Maven Projects` y seleccionar la carpeta que contiene `pom.xml`.
2. Configurar el JDK y el nivel de compilación en Java 17. Si se utiliza Lombok en el IDE, instalar su integración correspondiente.
3. Abrir `Run > Run Configurations > Spring Boot App` y seleccionar o crear una configuración para `EmployeeServiceApplication`.
4. En `Environment`, definir `DB_USERNAME`, `DB_PASSWORD`, `API_USERNAME`, `API_PASSWORD` y, si se requiere una URL distinta a la predeterminada, `DB_URL`.
5. Mantener seleccionada la opción `Append environment to native environment`, guardar la configuración y ejecutar.

## 3. Compilación y ejecución

Con MySQL iniciado y las variables de entorno configuradas, ejecutar:

```bash
mvn clean verify
mvn spring-boot:run
```

También se puede iniciar el archivo JAR generado por Maven:

```bash
java -jar target/employee-service-0.0.1-SNAPSHOT.jar
```

Utilizar uno de los dos métodos de arranque. Por defecto, la aplicación escucha en el puerto `8080`.

| Recurso | URL |
| --- | --- |
| API de empleados | [http://localhost:8080/employees](http://localhost:8080/employees) |
| Swagger UI | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) |
| Contrato OpenAPI (JSON) | [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs) |
| Health Check | [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) |
| Actuator Info | [http://localhost:8080/actuator/info](http://localhost:8080/actuator/info) |

Para comprobar el estado del servicio, consultar `/actuator/health`. Si sus indicadores se encuentran disponibles, la respuesta esperada es:

```json
{
  "status": "UP"
}
```

### Autenticación

Los seis endpoints de empleados requieren HTTP Basic. Se utiliza un usuario configurado mediante variables de entorno, con rol `USER`. No existe registro de usuarios ni almacenamiento de usuarios en MySQL.

Swagger UI, `/v3/api-docs` y `/actuator/health` permiten acceso sin autenticación. `/actuator/info` requiere autenticación.

En Swagger UI, seleccionar `Authorize`, introducir el usuario y contraseña de la API y ejecutar las operaciones. Desde una terminal, se puede comprobar el acceso con:

```bash
curl -i http://localhost:8080/employees
curl -i -u "$API_USERNAME" http://localhost:8080/employees
```

El primer comando devuelve `401 Unauthorized`; el segundo solicita la contraseña y devuelve `200 OK` si es correcta. En Windows se puede utilizar `curl.exe` y sustituir `$API_USERNAME` por `$env:API_USERNAME` en PowerShell.

La configuración de seguridad es stateless y desactiva CSRF para esta prueba de consumo directo de la API. HTTP Basic no cifra las credenciales; para una exposición fuera del entorno local se requiere HTTPS y revisar la configuración de seguridad, incluida la protección CSRF según el tipo de cliente.

## 4. API REST

Las peticiones con cuerpo deben utilizar `Content-Type: application/json`. Las respuestas con cuerpo se devuelven en JSON.

| Método | Endpoint | Operación | Respuesta exitosa | Errores controlados |
| --- | --- | --- | --- | --- |
| GET | `/employees` | Consultar todos los empleados | 200 | 401 |
| GET | `/employees/{id}` | Consultar por ID | 200 | 400, 401, 404 |
| POST | `/employees` | Registrar uno o varios empleados | 201 | 400, 401 |
| PUT | `/employees/{id}` | Actualizar un empleado de forma total o parcial | 200 | 400, 401, 404 |
| DELETE | `/employees/{id}` | Eliminar un empleado | 204 | 400, 401, 404 |
| GET | `/employees/search?name={name}` | Buscar por nombre parcial | 200 | 400, 401 |

### Modelo de datos

| Campo | Tipo JSON | Descripción |
| --- | --- | --- |
| `id` | Integer (64 bits) | Identificador generado por la base de datos. |
| `firstName` | String | Primer nombre. Obligatorio al crear, máximo 100 caracteres. |
| `middleName` | String o null | Segundo nombre. Opcional, máximo 100 caracteres. |
| `paternalSurname` | String | Apellido paterno. Obligatorio al crear, máximo 100 caracteres. |
| `maternalSurname` | String o null | Apellido materno. Opcional, máximo 100 caracteres. |
| `age` | Integer | Edad obligatoria al crear, mayor o igual a cero. |
| `sex` | String | Sexo. Obligatorio al crear, máximo 20 caracteres. |
| `birthDate` | String | Fecha de nacimiento obligatoria al crear, anterior al día actual, formato `dd-MM-yyyy`. |
| `position` | String | Puesto. Obligatorio al crear, máximo 150 caracteres. |
| `createdAt` | String | Fecha y hora local de alta, generada automáticamente. |
| `active` | Boolean | Estado del empleado. Predeterminado: `true` al crear si se omite o es null. |

`id` y `createdAt` forman parte de la respuesta y no se requieren en las peticiones de creación o actualización. La edad se almacena como un dato independiente de la fecha de nacimiento.

### Crear empleados

`POST /employees`

Ejemplo de creación individual:

```json
{
  "firstName": "Joseph",
  "middleName": "James",
  "paternalSurname": "Joestar",
  "maternalSurname": "Brown",
  "age": 30,
  "sex": "M",
  "birthDate": "04-12-1992",
  "position": "Java Developer",
  "active": true
}
```

Para registrar varios empleados en la misma petición, enviar un arreglo de objetos con la misma estructura:

```json
[
  {
    "firstName": "Joseph",
    "paternalSurname": "Joestar",
    "age": 30,
    "sex": "M",
    "birthDate": "04-12-1992",
    "position": "Java Developer"
  },
  {
    "firstName": "Maria",
    "paternalSurname": "Rocha",
    "age": 26,
    "sex": "F",
    "birthDate": "04-01-2000",
    "position": "Software Developer"
  }
]
```

En ambos casos se devuelve `201 Created` y un arreglo con los empleados registrados. Ejemplo de respuesta para una creación individual (identificador y timestamp ilustrativos):

```json
[
  {
    "id": 1,
    "firstName": "Joseph",
    "middleName": "James",
    "paternalSurname": "Joestar",
    "maternalSurname": "Brown",
    "age": 30,
    "sex": "M",
    "birthDate": "04-12-1992",
    "position": "Java Developer",
    "createdAt": "2026-12-02T08:28:25.619115",
    "active": true
  }
]
```

La creación múltiple es transaccional. Si uno de los empleados no cumple las validaciones, se rechaza la petición completa.

### Actualizar un empleado

`PUT /employees/1`

Enviar únicamente los campos que se desean modificar o todos los campos editables. Por ejemplo:

```json
{
  "position": "Senior Java Developer",
  "active": false
}
```

Los campos omitidos conservan su valor. `middleName` y `maternalSurname` admiten `null` explícito para eliminar su contenido. Los demás campos editables no admiten `null` explícito. Se devuelve `200 OK` con el empleado actualizado.

### Consultar y buscar empleados

- `GET /employees`: devuelve un arreglo con todos los empleados.
- `GET /employees/1`: devuelve el empleado correspondiente al identificador indicado.
- `GET /employees/search?name=jo`: busca coincidencias parciales en `firstName` y `middleName`, sin distinguir mayúsculas y minúsculas. La búsqueda utiliza una consulta parametrizada y trata `%` y `_` como caracteres literales.

Las consultas que devuelven arreglos responden con `200 OK` y `[]` cuando no existen coincidencias. Un identificador inexistente en una consulta individual devuelve `404 Not Found`.

### Eliminar un empleado

`DELETE /employees/1` elimina el registro y devuelve `204 No Content`, sin cuerpo. El identificador debe corresponder a un empleado existente. El campo `active` se administra de forma independiente mediante el endpoint de actualización.

### Manejo de errores

`GlobalExceptionHandler` centraliza las respuestas de las excepciones personalizadas, errores de validación, JSON inválido, tipos de parámetros incorrectos y parámetros obligatorios ausentes.

Ejemplo de respuesta `404 Not Found`:

```json
{
  "timestamp": "2026-12-02T15:27:39.314790900Z",
  "status": 404,
  "error": "Not Found",
  "message": "Employee not found with ID: 8",
  "path": "/employees/8"
}
```

Los datos inválidos generan `400 Bad Request`. Los errores de autenticación devuelven `401 Unauthorized` y son gestionados por Spring Security, fuera de `GlobalExceptionHandler`; no se garantiza la estructura `ErrorResponse` para ellos. Los detalles técnicos y el stack trace se registran en el servidor, mientras que el cliente recibe un mensaje controlado.

## 5. Arquitectura y estructura

El proyecto utiliza una arquitectura por capas con separación de las peticiones, respuestas, lógica de negocio y persistencia. El paquete base es `com.example.invex.employees`.

| Paquete | Responsabilidad |
| --- | --- |
| `controller` | Exposición de endpoints REST y códigos HTTP. |
| `service` | Contrato de las operaciones de negocio. |
| `service.impl` | Implementación de operaciones, validaciones y transacciones. |
| `repository` | Acceso a datos mediante Spring Data JPA. |
| `entity` | Modelo persistente de empleados. |
| `request` | Modelos de entrada y validación. |
| `response` | Modelos de salida de empleados y errores. |
| `mapper` | Conversión entre modelos de entrada, entidad y respuesta. |
| `exception` | Excepciones personalizadas. |
| `handler` | Manejo centralizado de excepciones. |
| `config` | Configuración de Spring Security y OpenAPI. |
| `filter` | Registro de headers HTTP permitidos. |

Se utiliza inyección de dependencias por constructor y operaciones funcionales con Streams. Las consultas de lectura se ejecutan en transacciones de solo lectura y las operaciones de escritura se ejecutan en transacciones propias. Las clases y los mensajes del API están escritos en inglés.

## 6. Pruebas automatizadas

Ejecutar la suite completa:

```bash
mvn clean verify
```

No se necesita iniciar MySQL ni configurar credenciales de MySQL o de la API para ejecutar las pruebas. Las pruebas de persistencia e integración utilizan H2 en memoria y el perfil `test`, definido en `src/test/resources/application-test.properties`. Las pruebas unitarias utilizan Mockito cuando corresponde.

| Clase de prueba | Casos |
| --- | ---: |
| `EmployeeServiceImplTest` | 21 |
| `EmployeeControllerTest` | 17 |
| `EmployeeIntegrationTest` | 11 |
| `EmployeeRepositoryTest` | 8 |
| `EmployeeMapperTest` | 7 |
| `EmployeeServiceApplicationTests` | 1 |
| `RequestLoggingFilterTest` | 6 |
| `SecurityConfigTest` | 6 |
| **Total** | **77** |

Los reportes de Maven Surefire se generan en `target/surefire-reports/`. La suite cubre las operaciones del API, validaciones, manejo de errores, búsqueda parcial, persistencia y actualizaciones parciales, incluida la eliminación de valores opcionales. También cubre autenticación HTTP Basic, acceso público a OpenAPI y Health Check, y registro de headers permitidos sin incluir credenciales de autenticación.

Resultado de los reportes incluidos en la última ejecución local (2 de diciembre de 2026): 77 pruebas, 0 fallos, 0 errores y 0 omitidas.

## 7. Logs y monitoreo

La configuración se encuentra en `src/main/resources/application.properties`. Los logs se escriben en la consola del proceso o en la pestaña Console del IDE. No se configura un archivo de log en esta versión.

- Nivel general: `INFO`.
- Paquete de la aplicación: `DEBUG`.
- Operaciones de creación, actualización y eliminación: `INFO`.
- Excepciones controladas: `WARN`, con detalle técnico y stack trace en `DEBUG`.

`RequestLoggingFilter` registra el método HTTP, la URI y los headers `Content-Type`, `Accept`, `User-Agent`, `Host` y `Content-Length` cuando están presentes. No incluye `Authorization`, `Cookie` ni `X-API-Key` en su lista de headers permitidos. Elimina saltos de línea CR y LF de los valores antes de registrarlos.

Actuator expone los endpoints `health` e `info`. El endpoint de salud no muestra detalles internos. Para un entorno con datos reales, se recomienda ajustar el nivel de logging para evitar registrar datos personales contenidos en las excepciones.

## 8. Evidencias y pruebas manuales

### Postman

Importar la [colección Employees](Evidencias/Employees.postman_collection.json) en Postman. Configurar la variable de colección `host` con el valor `http://localhost:8080`, ya que el archivo exportado no contiene un valor predeterminado.

Configurar también las variables `API_USERNAME` y `API_PASSWORD` con las credenciales de la aplicación. Las seis operaciones de empleados utilizan Basic Auth mediante estas variables; HealthCheck no requiere autenticación.

La colección incluye las seis operaciones del API, una consulta de salud y 14 ejemplos de peticiones y respuestas guardadas, con casos exitosos y errores controlados. Para reproducirlas en una base de datos nueva, crear empleados primero y utilizar los identificadores devueltos por el servidor en las consultas, actualizaciones y eliminaciones.

Los ejemplos guardados incluyen los códigos HTTP correspondientes a cada caso. Al ejecutar una petición, verificar el estado HTTP real según la tabla de la sección API REST.

### Swagger UI

Las capturas de la documentación se encuentran en [`Evidencias/Swagger`](Evidencias/Swagger/):

- [Vista general de los endpoints](Evidencias/Swagger/Completo.jpg)
- [Creación de empleados](Evidencias/Swagger/CreateEmployee.jpg)
- [Consulta por ID](Evidencias/Swagger/GetById.jpg)
- [Consulta de todos los empleados](Evidencias/Swagger/GetList.jpg)
- [Actualización](Evidencias/Swagger/UpdateById.jpg)
- [Eliminación](Evidencias/Swagger/DeleteById.jpg)
- [Búsqueda por nombre](Evidencias/Swagger/SearchByName.jpg)

Swagger permite ejecutar peticiones desde el navegador y documenta los códigos de respuesta, los DTO y la autenticación Basic. Si el ejemplo de `birthDate` muestra literalmente `dd-MM-yyyy`, sustituirlo por una fecha válida como `04-12-1992`. El POST admite un objeto individual o un arreglo no vacío, aunque el esquema generado pueda mostrar solamente el arreglo.

Las capturas pueden corresponder a etapas anteriores del desarrollo; consultar Swagger UI y `/v3/api-docs` en la aplicación en ejecución para revisar el contrato vigente.

### Evidencias adicionales

- [Integración continua](Evidencias/EvidenciaCICD.jpg)
- [Pipeline](Evidencias/EvidenciaPipeline.jpg)
- [Health Check](Evidencias/EvidenciaHealtCheck.jpg)
- [Autenticación exitosa](Evidencias/EvidenciaSecuritySuccess.jpg)
- [Acceso no autorizado](Evidencias/EvidenciaSecurityUnAuth.jpg)

## 9. Integración continua

El workflow [Employee Service CI](.github/workflows/ci.yml) se ejecuta en GitHub Actions sobre Ubuntu con Java 17 (Temurin).

Se activa al subir cambios a `master`, `develop` o ramas `feature-*`, y al abrir o actualizar Pull Requests hacia `develop` o `master`.

El pipeline descarga el código, configura Java y la caché de Maven, ejecuta `mvn -B clean verify` y publica los reportes de Surefire (`test-reports`) y el JAR de la aplicación (`employee-service`) como artefactos de la ejecución. Los reportes se intentan publicar incluso cuando las pruebas fallan. No requiere una instancia de MySQL ni credenciales de ejecución, ya que las pruebas utilizan H2 y credenciales ficticias.

## 10. Control de versiones y alcance

Se utiliza un flujo basado en Git Flow: las ramas `feature-*` se integran en `develop` y la versión final se integra en `master`. Los Pull Requests permiten revisar los cambios y ejecutar las comprobaciones automatizadas.

La implementación incluye los requisitos funcionales y técnicos de la evaluación, además de los siguientes extras:

| Extra | Estado |
| --- | --- |
| Spring Security | Implementado |
| Health Check (Actuator) | Implementado |
| Postman Collection | Implementado |
| Documentación del contrato API | Implementado |
| Registro de headers en logs | Implementado |
| Pipeline básico CI/CD | Integración continua (CI) implementada; CD no implementado |
| Dockerización | No implementada |

La contenerización y la entrega o despliegue continuo quedan fuera del alcance de esta versión. El proyecto se entrega para ejecución local mediante Maven o el JAR generado, con MySQL y las variables de entorno correspondientes.

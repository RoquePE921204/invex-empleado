# Employee Service

API REST para la gestión de empleados, desarrollada como parte de la evaluación técnica para la posición de Desarrollador Java Senior de INVEX. Permite registrar, consultar, actualizar, eliminar y buscar empleados por nombre.

## 1. Tecnologías y requisitos

- JDK 17 y Apache Maven 3.9.x (recomendado).
- Spring Boot 2.7.18, Spring MVC, Spring Data JPA y Hibernate.
- MySQL 8.0 para la ejecución de la aplicación y H2 en memoria para las pruebas.
- Bean Validation, Jackson y Lombok 1.18.46.
- Springdoc OpenAPI 1.8.0 y Swagger UI.
- Spring Boot Actuator, SLF4J y Logback.
- JUnit 5, Mockito y Spring Test.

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

La conexión se configura en `src/main/resources/application.properties` mediante las siguientes variables:

| Variable | Descripción | Valor |
| --- | --- | --- |
| `DB_URL` | URL JDBC de MySQL | `jdbc:mysql://localhost:3306/employees` (predeterminado) |
| `DB_USERNAME` | Usuario de MySQL | Obligatorio |
| `DB_PASSWORD` | Contraseña de MySQL | Obligatorio |

Ejemplo en PowerShell (Windows):

```powershell
$env:DB_URL = 'jdbc:mysql://localhost:3306/employees'
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = Read-Host 'MySQL password'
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
4. En `Environment`, definir `DB_USERNAME`, `DB_PASSWORD` y, si se requiere una URL distinta a la predeterminada, `DB_URL`.
5. Mantener seleccionada la opción `Append environment to native environment`, guardar la configuración y ejecutar.

## 3. Compilación y ejecución

Con MySQL iniciado y las variables de entorno configuradas, ejecutar:

```bash
mvn clean install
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

## 4. API REST

Las peticiones con cuerpo deben utilizar `Content-Type: application/json`. Las respuestas con cuerpo se devuelven en JSON.

| Método | Endpoint | Operación | Respuesta exitosa | Errores controlados |
| --- | --- | --- | --- | --- |
| GET | `/employees` | Consultar todos los empleados | 200 | |
| GET | `/employees/{id}` | Consultar por ID | 200 | 400, 404 |
| POST | `/employees` | Registrar uno o varios empleados | 201 | 400 |
| PUT | `/employees/{id}` | Actualizar un empleado de forma total o parcial | 200 | 400, 404 |
| DELETE | `/employees/{id}` | Eliminar un empleado | 204 | 400, 404 |
| GET | `/employees/search?name={name}` | Buscar por nombre parcial | 200 | 400 |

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

Los datos inválidos generan `400 Bad Request`. Los detalles técnicos y el stack trace se registran en el servidor, mientras que el cliente recibe un mensaje controlado.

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

Se utiliza inyección de dependencias por constructor y operaciones funcionales con Streams. Las consultas de lectura se ejecutan en transacciones de solo lectura y las operaciones de escritura se ejecutan en transacciones propias. Las clases y los mensajes del API están escritos en inglés.

## 6. Pruebas automatizadas

Ejecutar la suite completa:

```bash
mvn clean test
```

No se necesita iniciar MySQL ni configurar sus credenciales para ejecutar las pruebas. Las pruebas de persistencia e integración utilizan H2 en memoria y el perfil `test`, definido en `src/test/resources/application-test.properties`. Las pruebas unitarias utilizan Mockito cuando corresponde.

| Clase de prueba | Casos |
| --- | ---: |
| `EmployeeServiceImplTest` | 21 |
| `EmployeeControllerTest` | 17 |
| `EmployeeIntegrationTest` | 11 |
| `EmployeeRepositoryTest` | 8 |
| `EmployeeMapperTest` | 7 |
| `EmployeeServiceApplicationTests` | 1 |
| **Total** | **65** |

Los reportes de Maven Surefire se generan en `target/surefire-reports/`. La suite cubre las operaciones del API, validaciones, manejo de errores, búsqueda parcial, persistencia y actualizaciones parciales, incluida la eliminación de valores opcionales.

## 7. Logs y monitoreo

La configuración se encuentra en `src/main/resources/application.properties`. Los logs se escriben en la consola del proceso o en la pestaña Console del IDE. No se configura un archivo de log en esta versión.

- Nivel general: `INFO`.
- Paquete de la aplicación: `DEBUG`.
- Operaciones de creación, actualización y eliminación: `INFO`.
- Excepciones controladas: `WARN`, con detalle técnico y stack trace en `DEBUG`.

Actuator expone los endpoints `health` e `info`. El endpoint de salud no muestra detalles internos. Para un entorno con datos reales, se recomienda ajustar el nivel de logging para evitar registrar datos personales contenidos en las excepciones.

## 8. Evidencias y pruebas manuales

### Postman

Importar la [colección Employees](Evidencias/Employees.postman_collection.json) en Postman. Configurar la variable de colección `host` con el valor `http://localhost:8080`, ya que el archivo exportado no contiene un valor predeterminado.

La colección incluye las seis operaciones del API y 13 ejemplos de peticiones y respuestas guardadas, con casos exitosos y errores controlados. Para reproducirlas en una base de datos nueva, crear empleados primero y utilizar los identificadores devueltos por el servidor en las consultas, actualizaciones y eliminaciones.

Los ejemplos guardados pueden mostrar metadatos HTTP `200 OK` aunque su contenido corresponda a un error o a otro código de éxito. Al ejecutar una petición, verificar el estado HTTP real según la tabla de la sección API REST.

### Swagger UI

Las capturas de la documentación se encuentran en [`Evidencias/Swagger`](Evidencias/Swagger/):

- [Vista general de los endpoints](Evidencias/Swagger/Completo.jpg)
- [Creación de empleados](Evidencias/Swagger/CreateEmployee.jpg)
- [Consulta por ID](Evidencias/Swagger/GetById.jpg)
- [Consulta de todos los empleados](Evidencias/Swagger/GetList.jpg)
- [Actualización](Evidencias/Swagger/UpdateById.jpg)
- [Eliminación](Evidencias/Swagger/DeleteById.jpg)
- [Búsqueda por nombre](Evidencias/Swagger/SearchByName.jpg)

Swagger permite ejecutar peticiones desde el navegador. Los ejemplos autogenerados de fecha y algunos códigos HTTP de la documentación visual pueden diferir del contrato efectivo. Utilizar los ejemplos y códigos descritos en este README al realizar las pruebas.

## 9. Control de versiones y alcance

El repositorio se organiza mediante las ramas `master`, `develop` y `feature-desarrollo-inicial`, siguiendo la separación de desarrollo e integración de Git Flow.

El proyecto incluye Actuator, una colección Postman y documentación OpenAPI. Spring Security, Dockerización, pipeline CI/CD y registro de headers no están implementados en esta versión. La aplicación está destinada a la evaluación técnica y ejecución local; no incorpora autenticación ni autorización para exposición pública.

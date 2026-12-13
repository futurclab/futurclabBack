# Futurjob API

API REST del backend de **Futurjob**, una plataforma que conecta a **estudiantes de Formación Profesional** con **empresas** que ofrecen prácticas. Los estudiantes crean su perfil y se postulan a ofertas; las empresas publican ofertas y aceptan o rechazan las solicitudes; los administradores gestionan el catálogo y los usuarios.

Proyecto del *Trabajo Final del Primer Trimestre* de la asignatura **Entorno Servidor** (Spring Boot).

---

## Índice

1. [Tecnologías](#tecnologías)
2. [Arquitectura](#arquitectura)
3. [Modelo de datos](#modelo-de-datos)
4. [Requisitos previos](#requisitos-previos)
5. [Configuración](#configuración)
6. [Base de datos](#base-de-datos)
7. [Ejecución](#ejecución)
8. [Documentación Swagger y Actuator](#documentación-swagger-y-actuator)
9. [Seguridad](#seguridad)
10. [Endpoints](#endpoints)
11. [Lógica de negocio](#lógica-de-negocio)
12. [Caché](#caché)
13. [Gestión de errores](#gestión-de-errores)
14. [Pruebas](#pruebas)
15. [Flujo de trabajo con Git](#flujo-de-trabajo-con-git)
16. [Licencia](#licencia)

---

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje |
| Spring Boot 4.1.2 | Framework (Web MVC, Data JPA, Validation, Cache, Actuator) |
| Spring Security + JJWT 0.12.3 | Autenticación con JWT (access y refresh token) |
| BCrypt | Cifrado de contraseñas |
| MySQL + Hibernate | Base de datos y ORM (`ddl-auto: validate`) |
| MapStruct 1.6.3 | Converters entidad ↔ DTO |
| Lombok | Reducción de código repetitivo |
| Caffeine | Caché en memoria |
| springdoc-openapi 2.7.0 | Swagger UI / OpenAPI |
| Spring Boot Actuator | Observabilidad |
| JUnit 5 + Mockito + JaCoCo | Pruebas y cobertura |
| Spotless (google-java-format) | Formato automático del código al compilar |

## Arquitectura

Arquitectura **por capas**. Cada capa solo habla con la inmediatamente inferior:

```
Controller  →  Service  →  Repository  →  Base de datos
   │             │
  DTO        Entidades JPA
   └── Converter (MapStruct) ──┘
```

```
src/main/java/org/vedruna/futurjob
├── config/                 Seguridad, caché, OpenAPI y propiedades de autenticación
├── filter/                 JwtAuthenticationFilter (valida el token en cada petición)
├── controller/             Interfaces de los controladores (rutas + documentación Swagger)
│   ├── impl/               Implementaciones de los controladores (devuelven ResponseEntity)
│   ├── dto/                DTOs validados con Hibernate Validator (y authdto/ para login/registro)
│   ├── converter/          Converters MapStruct (entidad ↔ DTO)
│   └── handler/            @RestControllerAdvice: captura de excepciones
├── service/                Interfaces de los servicios
│   └── impl/               Lógica de la aplicación
└── persistance/
    ├── model/              Entidades JPA
    ├── repository/         Repositorios Spring Data (solo los métodos que se usan)
    └── exception/          Excepciones personalizadas
```

Decisiones de diseño:

- **Nunca se expone una entidad ni la contraseña.** Todas las respuestas son DTOs; las relaciones viajan solo como ids.
- **Los servicios no lanzan excepciones de Java**, solo excepciones propias (`ResourceNotFoundException`, `DuplicateResourceException`, `InvalidOperationException`, `InvalidPasswordException`, `InvalidRefreshTokenException`, `UserNotFoundException`).
- **Todos los controladores devuelven `ResponseEntity`** con el código HTTP adecuado.

## Modelo de datos

Base de datos MySQL `futurclab` con 12 tablas:

| Tabla | Descripción |
|---|---|
| `rol` | Roles de la aplicación (`ADMIN`, `USER`, `STUDENT`, `COMPANY`) |
| `usuario` | Cuentas: `nombre_usuario` y `gmail` únicos, contraseña BCrypt, fechas de alta y expiración, `bloqueado`, `activo` |
| `perfil_estudiantes` | Perfil del estudiante (1:1 con usuario); pertenece a un ciclo y a un centro |
| `perfil_empresa` | Perfil de empresa (1:1 con usuario) |
| `perfil_administradores` | Perfil de administrador (1:1 con usuario) |
| `centro` | Centros educativos |
| `rama` | Ramas profesionales |
| `ciclo` | Ciclos formativos (cada uno pertenece a una rama) |
| `habilidad` | Catálogo de habilidades |
| `estudiante_habilidad` | Tabla intermedia N:M entre estudiantes y habilidades |
| `oferta` | Ofertas de prácticas (de una empresa y de una rama) |
| `solicitudes` | Postulaciones de un estudiante a una oferta |

Relaciones principales:

- **Un usuario tiene un solo rol y un rol tiene muchos usuarios** (`usuario.Rol_idRol`).
- Cada perfil (estudiante, empresa o administrador) pertenece a un único usuario (relación 1:1).
- Una rama tiene muchos ciclos y muchas ofertas; una empresa publica muchas ofertas.
- Un estudiante tiene muchas habilidades y muchas solicitudes; una oferta recibe muchas solicitudes.

## Requisitos previos

- **JDK 21**
- **MySQL** en ejecución
- Maven (se incluye el wrapper: `./mvnw`)

## Configuración

La aplicación lee su configuración de **variables de entorno** o de un fichero `.env` en la raíz del proyecto (no se sube a Git).

1. Copia la plantilla:

   ```bash
   cp .env.example .env
   ```

2. Rellena los valores:

   | Variable | Descripción | Obligatoria |
   |---|---|---|
   | `DB_URL` | URL JDBC, p. ej. `jdbc:mysql://localhost:3306/futurclab` | Sí* |
   | `DB_USERNAME` | Usuario de MySQL | Sí* |
   | `DB_PASSWORD` | Contraseña de MySQL | Sí |
   | `JWT_ACCESS_SECRET` | Clave de firma del access token (Base64, mínimo 32 bytes) | Sí |
   | `JWT_REFRESH_SECRET` | Clave de firma del refresh token (Base64, mínimo 32 bytes) | Sí |
   | `JWT_ACCESS_EXPIRATION` | Duración del access token en ms (por defecto `3600000`, 1 h) | No |
   | `JWT_REFRESH_EXPIRATION` | Duración del refresh token en ms (por defecto `604800000`, 7 días) | No |

   \* Tienen valor por defecto en `application.yaml`, pero esa URL exige SSL (`sslMode=REQUIRED`), así que en local conviene definir `DB_URL` sin ese parámetro.

3. Genera claves JWT seguras con:

   ```bash
   openssl rand -base64 32
   ```

## Base de datos

Con MySQL arrancado, ejecuta los scripts de la raíz **en este orden**:

```bash
mysql -u <usuario> -p < schema.sql   # crea la base de datos futurclab y todas las tablas
mysql -u <usuario> -p < data.sql     # roles, usuario administrador, ramas y ciclos iniciales
```

`data.sql` crea los roles `ADMIN`, `USER`, `STUDENT` y `COMPANY` y el usuario **`admin`** (`admin@localhost.es`) con la contraseña cifrada en BCrypt dentro del propio script.

> Hibernate está configurado con `ddl-auto: validate`: **no crea ni modifica tablas**, solo comprueba que las entidades coinciden con el esquema. Si no has ejecutado `schema.sql`, la aplicación no arrancará.

## Ejecución

```bash
# Arrancar la API (http://localhost:8080)
./mvnw spring-boot:run

# Compilar y empaquetar
./mvnw clean install -DskipTests

# Ejecutar las pruebas
./mvnw test
```

Al compilar, **Spotless** reformatea el código automáticamente con google-java-format.

## Documentación Swagger y Actuator

| Recurso | URL | Acceso |
|---|---|---|
| Swagger UI | <http://localhost:8080/swagger-ui.html> | Público |
| OpenAPI (JSON) | <http://localhost:8080/v3/api-docs> | Público |
| Actuator `health` e `info` | <http://localhost:8080/actuator/health> | Público |
| Resto de Actuator (`metrics`, …) | <http://localhost:8080/actuator/metrics> | Solo `ADMIN` |

Todos los controladores y DTOs están documentados con anotaciones de Swagger (`@Tag`, `@Operation`, `@ApiResponses`, `@Parameter`, `@Schema`).

**Probar endpoints protegidos desde Swagger UI:**

1. Ejecuta `POST /api/v1/auth/login` y copia el `access_token` de la respuesta.
2. Pulsa el botón **Authorize** (candado), pega el token **sin** la palabra `Bearer` y confirma.
3. Los endpoints protegidos ya se pueden probar desde la interfaz.

## Seguridad

- **Autenticación JWT sin estado (stateless).** El login devuelve un `access_token` (1 h) y un `refresh_token` (7 días), firmados con claves distintas. El cliente envía el access token en `Authorization: Bearer <token>`.
- **Contraseñas cifradas con BCrypt.** Nunca se devuelven en ninguna respuesta.
- **Autorización por rol** con `@PreAuthorize("hasRole('ADMIN')")` en los endpoints de administración.
- **Cuenta bloqueada, deshabilitada o caducada** → no puede iniciar sesión ni renovar el token.
- **Bloqueo por intentos fallidos:** 3 logins fallidos seguidos bloquean la cuenta (ver [Lógica de negocio](#lógica-de-negocio)).

Endpoints públicos: registro, login, refresh, `GET /api/v1/main/public`, Swagger y `health`/`info`. **Todo lo demás exige token.**

Roles disponibles: `ADMIN` (administración completa), `USER` (el que se asigna en el registro), `STUDENT` y `COMPANY`.

## Endpoints

Prefijo de todas las rutas: `/api/v1`. Los recursos CRUD siguen el mismo patrón:

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/{recurso}` | Buscar todos |
| `GET` | `/{recurso}/{id}` | Buscar por id |
| `POST` | `/{recurso}` | Insertar |
| `PUT` | `/{recurso}/{id}` | Editar completo |
| `DELETE` | `/{recurso}/{id}` | Borrar |

### Autenticación (`/auth`)

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| `POST` | `/auth/register` | Público | Registra un usuario con rol `USER` |
| `POST` | `/auth/login` | Público | Devuelve access y refresh token |
| `POST` | `/auth/refresh` | Público | Renueva el access token |
| `GET` | `/auth/me` | Autenticado | Datos del usuario autenticado |
| `PUT` | `/auth/change-password` | Autenticado | Cambia la contraseña (actual + nueva) |

### Recursos CRUD

| Recurso | Ruta | Lectura (`GET`) | Escritura (`POST`/`PUT`/`DELETE`) |
|---|---|---|---|
| Usuarios | `/users` | `ADMIN` | `ADMIN` |
| Roles | `/roles` | `ADMIN` | `ADMIN` |
| Perfiles de estudiante | `/student-profiles` | `ADMIN` | `ADMIN` |
| Perfiles de empresa | `/company-profiles` | `ADMIN` | `ADMIN` |
| Perfiles de administrador | `/admin-profiles` | `ADMIN` | `ADMIN` |
| Solicitudes | `/applications` | `ADMIN` | `ADMIN` |
| Ofertas | `/offers` | Autenticado | `ADMIN` |
| Centros | `/centers` | Autenticado | `ADMIN` |
| Ramas | `/branches` | Autenticado | `ADMIN` |
| Ciclos | `/cycles` | Autenticado | `ADMIN` |
| Habilidades | `/skills` | Autenticado | `ADMIN` |

### Endpoints con lógica de negocio

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| `GET` | `/offers/open` | Autenticado | Ofertas abiertas y aprobadas por moderación |
| `POST` | `/offers/{id}/apply` | Autenticado | El estudiante autenticado se postula a una oferta |
| `PUT` | `/applications/{id}/status` | Autenticado* | La empresa dueña de la oferta (o un admin) acepta o rechaza una solicitud |

\* La comprobación de que el usuario es la empresa dueña de la oferta o un administrador se hace en el servicio.

### Endpoints de prueba (`/main`)

`GET /main/public` (público), `GET /main/private` (autenticado) y `GET /main/admin` (`ADMIN`). Sirven para comprobar los niveles de acceso.

### Ejemplos

```bash
# Registro
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"maria_lopez","password":"Secreta123","email":"maria@example.com"}'

# Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"maria_lopez","password":"Secreta123"}'

# Cambiar la contraseña
curl -X PUT http://localhost:8080/api/v1/auth/change-password \
  -H "Authorization: Bearer <access_token>" \
  -H "Content-Type: application/json" \
  -d '{"currentPassword":"Secreta123","newPassword":"NuevaSecreta456"}'

# Postularse a una oferta
curl -X POST http://localhost:8080/api/v1/offers/1/apply \
  -H "Authorization: Bearer <access_token>" \
  -H "Content-Type: application/json" \
  -d '{"message":"Me interesa mucho esta oferta."}'
```

Respuesta del login:

```json
{
  "token_type": "Bearer",
  "access_token": "eyJhbGciOiJIUzI1NiJ9...",
  "expires_in": 3600,
  "refresh_token": "eyJhbGciOiJIUzI1NiJ9...",
  "scope": null
}
```

## Lógica de negocio

### Postularse a una oferta (`POST /offers/{id}/apply`)

- El estudiante se obtiene **del token**, no del cuerpo de la petición.
- La oferta debe estar `ABIERTA` y `APROBADA` por la moderación.
- Un estudiante no puede postularse dos veces a la misma oferta.
- Se crea una solicitud en estado `PENDIENTE` con la fecha de hoy.
- Errores: `404` si la oferta no existe o el usuario no tiene perfil de estudiante; `409` si la oferta no está abierta o ya se había postulado.

### Responder una solicitud (`PUT /applications/{id}/status`)

- Solo la **empresa dueña de la oferta** o un **administrador** pueden responder (`403` en otro caso).
- El estado nuevo debe ser `ACEPTADA` o `RECHAZADA`.
- Solo se puede responder una solicitud `PENDIENTE`; una vez respondida no se puede cambiar (`409`).

### Bloqueo por intentos de login fallidos

- Cada login fallido se cuenta en una **caché en memoria** (Caffeine, caduca a los 15 minutos).
- Al **tercer fallo seguido** la cuenta se bloquea (`isLocked = true`) y el contador se reinicia.
- Un login correcto reinicia el contador.
- Una cuenta bloqueada solo la desbloquea un administrador (`PUT /users/{id}` con `isLocked: false`).

### Cambio de contraseña (`PUT /auth/change-password`)

- Recibe la contraseña actual y la nueva (8–100 caracteres).
- Se comprueba la actual contra el hash BCrypt; si no coincide, `400`. La nueva debe ser distinta de la actual.
- La nueva se guarda cifrada con BCrypt y se renuevan las credenciales del usuario.

## Caché

Caché en memoria con **Caffeine**, activada con `@EnableCaching`:

| Caché | Contenido | Caducidad | Tamaño máximo |
|---|---|---|---|
| `roles`, `centers`, `branches`, `cycles`, `skills` | Consultas de datos de referencia (`@Cacheable`) | 10 min | 1000 |
| `loginAttempts` | Contador de intentos de login fallidos por usuario | 15 min | 10 000 |

Las operaciones de creación, edición y borrado invalidan la caché correspondiente con `@CacheEvict`.

## Gestión de errores

Un `@RestControllerAdvice` captura todas las excepciones y devuelve un mensaje personalizado con el código HTTP adecuado:

| Código | Cuándo |
|---|---|
| `400` | Datos no válidos (validaciones de los DTO), contraseña actual incorrecta |
| `401` | Credenciales incorrectas, token ausente, caducado o no válido |
| `403` | Sin permisos para la operación |
| `404` | Recurso no encontrado |
| `409` | Duplicados, recurso en uso o estado de la operación no válido |

Existe también un manejador específico para los errores de Spring Security.

## Pruebas

- **Colección de peticiones HTTP:** [`request.http`](request.http) (extensión *REST Client* de VS Code) con unas 140 peticiones que cubren toda la API: registro, login, CRUD de todos los recursos, casos de error, bloqueo de cuenta, cambio de contraseña y lógica de negocio.
  1. Arranca la API con la base de datos cargada.
  2. Ejecuta las peticiones **de arriba abajo**; los ids y tokens se reutilizan automáticamente.
  3. Ejecuta la sección final de **limpieza** para poder repetir la prueba.
- **Pruebas unitarias** (JUnit 5 + Mockito) de converters, controladores, servicios, filtro JWT y manejadores de excepciones: `./mvnw test`.
- **Cobertura** con JaCoCo: el informe se genera en `target/site/jacoco/index.html` tras ejecutar las pruebas.

## Flujo de trabajo con Git

El proyecto sigue **GitFlow**:

- `main`: versión estable.
- `develop`: integración del desarrollo.
- `feature/*`: una rama por funcionalidad (`feature/seguridad`, `feature/login-intentos`, `feature/cambio-password`, `feature/logica-negocio`…), que se integra en `develop`.

## Licencia

Consulta el fichero [LICENSE](LICENSE).

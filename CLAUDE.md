# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

`usuarios`: Spring Boot 4.2.0 / Java 21 / Maven REST service for managing application users (code and identifiers are in Spanish). Persistence is PostgreSQL via Spring Data JPA. Base package: `ce.ventas.usuarios`.

## Commands

Use the Maven wrapper (`./mvnw` in bash, `.\mvnw.cmd` in PowerShell).

- Build/compile: `./mvnw -DskipTests compile`
- Run: `./mvnw spring-boot:run` (needs PostgreSQL up; serves on port 8080)
- All tests: `./mvnw test`
- Single test: `./mvnw test -Dtest=UsuarioDomainValidationTest` (or `-Dtest=Clase#metodo`)

`UsuarioDomainValidationTest` is a plain JUnit test and needs no database. `UsuariosApplicationTests` has `@SpringBootTest` and `@Test` commented out; re-enabling it requires a reachable database.

## API

Every endpoint requires `Authorization: Bearer <token>` (token from `POST /auth/login`) **except** `POST /auth/login`, `POST /usuarios` (self-registration), `/actuator/health/**` and `/error`. A missing, malformed, tampered, wrongly-issued or expired token gives `401` with a `ProblemDetail` body and a `WWW-Authenticate: Bearer` header. Authentication only: there are no roles, so any logged-in user can read, update or delete any other user.

- `GET /usuarios/{id}` → `200` with `UsuarioResponse`, or `404` if the id doesn't exist.
- `GET /usuarios?nombre=<texto>` → `200` with a `List<UsuarioResponse>` of users whose name contains the text (case-insensitive, ordered by name, `[]` when nothing matches). `nombre` is required and must not be blank, otherwise `400`. Not paginated.
- `PUT /usuarios/{id}` (JSON body `UsuarioUpdateRequest`: `nombre`, `correoElectronico` required; `password` optional) → `200` with `UsuarioResponse`; `404` if the id doesn't exist; `409` if the email belongs to a *different* user; `400` on validation errors. Omitting `password` keeps the stored hash; sending it stores a new BCrypt hash. `id` and `fechaRegistro` are never modified.
- `DELETE /usuarios/{id}` → `204` with no body, or `404` if the id doesn't exist. The delete is physical (no soft delete).
- `POST /auth/login` (JSON body `LoginRequest`: `correoElectronico`, `password`) → `200` with `LoginResponse` (`token`, `tipo: "Bearer"`, `expiraEnSegundos`); `401` for wrong password *or* unknown email (same message on purpose); `400` on malformed body.
- `POST /usuarios` (JSON body `UsuarioCreateRequest`: `nombre`, `correoElectronico`, `password`) → `201` with `Location` header and `UsuarioResponse`; `400` on validation errors; `409` if the email already exists.

On Windows PowerShell use `curl.exe`, not `curl` (which is an alias of `Invoke-WebRequest`), and escape the quotes inside the JSON body.

## Architecture

Layered flow, each layer in its own package:

`controller` → `service` (interface) / `service.impl` → `datasource` → `repository` (Spring Data JPA) → `entities`

- **Three models per user:**
  - `entities/UsuarioEntity`: JPA, mutable, Lombok getters/setters, table `usuarios`.
  - `domain/UsuarioDomain`: immutable record with Lombok `@Builder` and Bean Validation annotations (`@NotBlank` on `nombre`/`password`, `@NotBlank` + `@Email` on `correoElectronico`).
  - `dto/UsuarioCreateRequest` (input, validated with `@Valid` in the controller) and `dto/UsuarioResponse` (output, **without `password`**).
  - Services only see `UsuarioDomain`; `UsuarioEntity` must not leak out of `datasource`/`repository`. Controllers never return `UsuarioDomain` directly, always `UsuarioResponse`.
- **`datasource/UsuarioDataSource`** is a `@Repository` adapter that wraps `UsuarioRepository` and converts entities to domain objects with the mapper. `getUsuarioById` returns `null` when nothing is found; the service layer turns that into an exception.
- **`mapping/UsuarioMapper`** is a MapStruct interface (`componentModel = "spring"`) mapping entity ↔ domain (plus lists), `UsuarioCreateRequest` → domain (ignores `id` and `fechaRegistro`) and domain → `UsuarioResponse`. The implementation is generated into `target/generated-sources/annotations` at compile time.
- **Creation flow (`UsuarioServiceImpl.crearUsuario`):** the service class is `@Validated` and the `UsuarioService` interface declares `crearUsuario(@Valid UsuarioDomain)`, so the domain is validated a second time on entry (validation annotations on parameters must live on the interface, not be redeclared in the impl). Then it rejects duplicate emails, hashes the password with the `PasswordEncoder`, sets `fechaRegistro = Instant.now()` (the entity's `@ColumnDefault` only applies to generated DDL) and saves.
- **Update flow (`UsuarioServiceImpl.actualizarUsuario`):** loads the current user (404 if missing), rejects the email only if `existsByCorreoElectronicoAndIdNot(correo, id)` finds another user, then saves a rebuilt `UsuarioDomain` keeping `id` and `fechaRegistro`. `UsuarioDomain.password` is `@NotBlank`, which is why this method is *not* annotated `@Valid`: the optional password means validation of updates lives only in `UsuarioUpdateRequest` in the controller. The mapper builds the domain from `UsuarioUpdateRequest` with `password` possibly `null`; `null` means "keep the current one".
- **Delete flow:** `eliminarUsuario` checks `existsById` first so a missing id yields `UsuarioNotFoundException` (404) instead of Spring Data's silent no-op.
- **Search by name:** `UsuarioRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc` is a derived query; Spring Data escapes `%` and `_` in the argument, so they match literally. The service trims the text before searching. Controller parameter constraints (`@RequestParam @NotBlank`) rely on Spring's built-in method validation, so the controller must not be annotated with `@Validated`.
- **Login and JWT:** `AuthServiceImpl.login` looks the user up by email (`UsuarioDataSource.getUsuarioByCorreoElectronico`, returns `null` if absent), compares the password with BCrypt and returns a token from `security/JwtService`. When the email doesn't exist it still runs `matches` against a precomputed filler hash so response time doesn't reveal which emails are registered. `JwtService` signs HS256 tokens with Nimbus JOSE (`iss=usuarios`, `sub=<id>`, claims `correo` and `nombre`, `iat`, `exp`); it never includes the password. Tokens are validated by Spring Security's OAuth2 resource server: the `JwtDecoder` bean in `config/SecurityConfig` checks the HS256 signature with the same `jwt.secret`, the `usuarios` issuer and the expiry. Tokens are stateless and there is no refresh or revocation: a token stays valid until it expires even if its user was deleted or changed password. Other services can validate tokens by using the same secret and issuer.
- **Security config:** `config/SecurityConfig` defines the `BCryptPasswordEncoder` bean (password hashing), the `JwtDecoder` and the `SecurityFilterChain` (stateless, CSRF disabled, public matchers listed in the API section, everything else authenticated, 401 entry point returning a JSON `ProblemDetail`). When adding an endpoint that must be public, add it to the `permitAll` matchers there; otherwise it is protected by default. Errors raised by Spring Security filters never reach `GlobalExceptionHandler`, so their JSON bodies are written by hand in this class.
- **Errors:** `exception/GlobalExceptionHandler` (`@RestControllerAdvice`) returns RFC 7807 `ProblemDetail` bodies:
  - `UsuarioNotFoundException` → 404
  - `CorreoDuplicadoException` → 409
  - `CredencialesInvalidasException` → 401
  - Every 400 goes through `problemaDeValidacion` and has the same shape: `detail` = "La solicitud tiene N errores" and `errores`, a **list** of `{campo, mensaje}` (`exception/ErrorCampo`) containing *all* the problems at once, sorted by `campo` then `mensaje`. A field can appear several times (e.g. an empty `password` fails both `@NotBlank` and `@Size`).
  - Handled sources: `MethodArgumentNotValidException` (request body), `ConstraintViolationException` (service/domain), `HandlerMethodValidationException` (`@RequestParam` constraints), `MissingServletRequestParameterException`, `MethodArgumentTypeMismatchException` (e.g. `/usuarios/abc`) and `HttpMessageNotReadableException` (missing or malformed JSON, reported as `campo: "cuerpo"`).
  - 404, 409 and 401 (credentials) carry only `title`/`detail`, no `errores`.
  - Without these handlers Spring's default error body (not `ProblemDetail`) would be returned, so route any new kind of request validation through `problemaDeValidacion`.

## Build gotchas

- Lombok and MapStruct must both run as annotation processors. The `maven-compiler-plugin` config in `pom.xml` lists `lombok`, `lombok-mapstruct-binding` and `mapstruct-processor` in `annotationProcessorPaths`, in both the compile and testCompile executions. Keep that order and keep both executions in sync when changing it, or mappers will see no Lombok getters/builders.
- Spring Boot 4 renamed the web starter: use `spring-boot-starter-webmvc`, not `spring-boot-starter-web`. Without a web starter the app starts and exits immediately with no Tomcat. Do not add a bare `spring-web` dependency with an explicit old version.
- Spring Boot 4 no longer manages the `nimbus-jose-jwt` version, so `pom.xml` pins it through the `nimbus-jose-jwt.version` property (same for `mapstruct.version`). A dependency without a version fails with "'dependencies.dependency.version' is missing".
- Spring Boot 4 starter names for security: `spring-boot-starter-security` and `spring-boot-starter-security-oauth2-resource-server` (not `...-oauth2-resource-server`). Adding Spring Security protects every endpoint by default, so curl tests need a token.
- Bean Validation needs `spring-boot-starter-validation`; without it `@Valid`/`@Validated` are silently ignored.

## Configuration and database

`src/main/resources/application.properties` points at a local PostgreSQL database named `emporio`. The name is intentional: the database is shared by the wider sales application and is expected to gain more tables (clientes, productos, facturas, boletas, etc.), while this service only owns the `usuarios` table. The credentials are in plain text. Treat the file as holding local-dev values only; don't commit real credentials.

JWT settings: `jwt.secret` (at least 32 bytes, or `JwtService` refuses to start; defaults to a dev-only value, override with the `JWT_SECRET` environment variable anywhere else) and `jwt.expiration-minutes` (60).

The schema is not auto-created (no `ddl-auto` set) and Hibernate does not alter existing columns, so the `usuarios` table must already exist with columns `id_usuario`, `nombre`, `correo_electronico`, `password`, `fecha_registro`. Because passwords are BCrypt hashes (60 chars), the `password` column must be at least `varchar(60)`; `UsuarioEntity` declares `length = 60`, so an existing table created with `varchar(20)` needs `ALTER TABLE usuarios ALTER COLUMN password TYPE varchar(60);`. BCrypt only uses the first 72 bytes, hence the 72-char maximum in `UsuarioCreateRequest`. Rows created before hashing was added hold plaintext passwords.

Email uniqueness is checked in the service (`existsByCorreoElectronico`) and also backed by a unique constraint on `correo_electronico` in the database (`usuarios_correo_electronico_key`). Two concurrent requests with the same email can pass the service check, and the loser then fails with a `DataIntegrityViolationException` that is not handled (it would surface as a 500).

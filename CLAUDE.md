# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

`usuarios`: Spring Boot 4.2.0 / Java 21 / Maven REST service for managing application users (code and identifiers are in Spanish). Persistence is PostgreSQL via Spring Data JPA. Base package: `ce.ventas.usuarios`.

## Commands

Use the Maven wrapper (`./mvnw` in bash, `.\mvnw.cmd` in PowerShell).

- Build/compile: `./mvnw -DskipTests compile`
- Run: `./mvnw spring-boot:run` (needs PostgreSQL up; serves on port 8080)
- All tests: `./mvnw test`
- Single test: `./mvnw test -Dtest=UsuariosApplicationTests#contextLoads`

The only test (`UsuariosApplicationTests`) currently has `@SpringBootTest` and `@Test` commented out, so `mvn test` runs nothing meaningful. Re-enabling it requires a reachable database.

## Architecture

Layered flow, each layer in its own package:

`controller` → `service` (interface) / `service.impl` → `datasource` → `repository` (Spring Data JPA) → `entities`

- **Two models per user:** `entities/UsuarioEntity` (JPA, mutable, Lombok getters/setters, table `usuarios`) and `domain/UsuarioDomain` (immutable record with Lombok `@Builder`). Controllers and services only see `UsuarioDomain`; `UsuarioEntity` must not leak out of `datasource`/`repository`.
- **`datasource/UsuarioDataSource`** is a `@Repository` adapter that wraps `UsuarioRepository` and converts entities to domain objects with the mapper. It returns `null` when nothing is found; the service layer turns that into an exception.
- **`mapping/UsuarioMapper`** is a MapStruct interface (`componentModel = "spring"`) that maps both directions plus lists. The implementation is generated into `target/generated-sources/annotations` at compile time.
- **Errors:** services throw `exception/UsuarioNotFoundException`; `exception/GlobalExceptionHandler` (`@RestControllerAdvice`) converts it to an RFC 7807 `ProblemDetail` with HTTP 404.

## Build gotchas

- Lombok and MapStruct must both run as annotation processors. The `maven-compiler-plugin` config in `pom.xml` lists `lombok`, `lombok-mapstruct-binding` and `mapstruct-processor` in `annotationProcessorPaths`, in both the compile and testCompile executions. Keep that order and keep both executions in sync when changing it, or mappers will see no Lombok getters/builders.
- Spring Boot 4 renamed the web starter: use `spring-boot-starter-webmvc`, not `spring-boot-starter-web`. Without a web starter the app starts and exits immediately with no Tomcat.

## Configuration

`src/main/resources/application.properties` points at a local PostgreSQL database named `emporio` (the project's former name) with credentials in plain text. Treat the file as holding local-dev values only; don't commit real credentials. Schema is not auto-created (no `ddl-auto` set), so the `usuarios` table must already exist with columns `id_usuario`, `nombre`, `correo_electronico`, `password`, `fecha_registro`.

`UsuarioEntity.password` is stored and passed through as plain text with `length = 20`; there is no hashing yet.

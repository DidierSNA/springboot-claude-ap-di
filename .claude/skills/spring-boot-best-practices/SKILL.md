---
name: spring-boot-best-practices
description: Creates Spring Boot projects (REST API or Spring MVC monolith with Thymeleaf + Tailwind) using the official Spring Initializr with this course's conventions — Java 21, latest stable Spring Boot 4.x, Maven + Maven Wrapper, jar, application.properties, groupId dev.didier.course.cloud.springboot — and a layered controller/service/repository/model architecture with DTO records and explicit Mapper classes. Use this skill whenever the user asks to create, scaffold or start a Spring Boot / Spring Web API, backend, microservice or web monolith ("crea una API básica con spring boot", "nuevo proyecto spring", "monolito spring web"), AND whenever they ask to create, add or modify a Spring entity, DTO, mapper, repository, service or controller (including CRUD endpoints, Thymeleaf views or adding JPA/Hibernate/PostgreSQL persistence) in a Spring project, even if they don't mention the skill or "best practices".
---

# Spring Boot best practices

This skill encodes the conventions of a Spring Boot course so every project and every
new layer looks the same. Two kinds of tasks reach it:

1. **New project** — scaffold with Spring Initializr, then lay down the layered structure.
2. **Change an existing project** — add or modify an entity / DTO / mapper / repository /
   service / controller / view following the same layering.

For either, first look at the workspace: if a `pom.xml` exists, it's task 2 — read it and the
existing base package and follow what's there instead of regenerating anything.

## Project conventions (fixed)

| Setting | Value |
|---|---|
| Generator | Official Spring Initializr, https://start.spring.io (never hand-write the pom) |
| Build | Maven, with Maven Wrapper (`.mvn/`, `./mvnw`, `./mvnw.cmd`) |
| Java | 21 |
| Spring Boot | newest **stable** version ≥ 4.1.2 offered by start.spring.io (no SNAPSHOT/M/RC) |
| Packaging | jar |
| Config | `application.properties` (not YAML) |
| groupId | `dev.didier.course.cloud.springboot` |
| artifactId / name | the workspace directory name |
| Base package | `dev.didier.course.cloud.springboot.{artifactId}.app` |
| Base dependencies | `web`, `validation`, `springdoc-openapi` (OpenAPI UI), `devtools`, `actuator` |
| On demand only | `data-jpa` + `postgresql` (persistence), `thymeleaf` (web UI) |

The artifactId is a directory name and may not be a valid Java identifier, so the package
segment is normalized: lowercase, keep only `[a-z0-9]`, prefix `_` if it starts with a digit
(`my-shop` → `myshop`, `2-spring-di` → `_2springdi`). The bundled script does this.

**Persistence is opt-in.** Don't add Spring Data JPA, Hibernate or PostgreSQL unless the user
asks for persistence (mentions JPA, Hibernate, a database, PostgreSQL, "persistir", "guardar en
base de datos", entities/repositories backed by a DB…). A plain "API básica" starts without it:
an app with JPA on the classpath and no datasource fails at startup, and the course wants
students to add the database as a deliberate step.

## Task 1 — New project

1. Decide the flags from the request:
   - `--jpa` only if persistence was asked for.
   - `--web-ui` only for a web monolith with server-rendered pages (Thymeleaf). A REST API doesn't get it.
2. Run the bundled script from the workspace root (it queries start.spring.io for the newest
   stable Boot version and Java 21 availability, downloads the zip, extracts it in place without
   overwriting existing files such as `CLAUDE.md` or `.claude/`, sets `./mvnw` executable and
   creates the layer packages):
   ```bash
   bash .claude/skills/spring-boot-best-practices/scripts/create_project.sh [--jpa] [--web-ui]
   ```
   If the skill lives elsewhere, use its real path. If the network is unavailable, say so —
   don't fabricate a pom from memory.
3. Fill `src/main/resources/application.properties` (see `references/configuration.md`).
4. Create the layered code for whatever resource the user described. If they only asked for a
   "basic API" with no domain, create one small example resource (e.g. `Product`) so the layers
   are visible end to end. Follow `references/layers.md`.
5. For a web monolith, add the Thymeleaf layout from `references/thymeleaf-tailwind.md`.
6. Make sure `CLAUDE.md` exists at the workspace root with the skill registration (see
   "CLAUDE.md registration" below).
7. Verify: `./mvnw -q -DskipTests compile`. If the local JDK is older than 21 the script prints a
   warning; report that to the user instead of downgrading `java.version`.
8. Tell the user how to run it: `./mvnw -DskipTests spring-boot:run`, plus Swagger UI
   (`http://localhost:8080/swagger-ui.html`) and actuator health (`/actuator/health`).

## Task 2 — Add or modify layers in an existing project

- Read `pom.xml` and find the base package (the `@SpringBootApplication` class). Put new code in
  that package's layer sub-packages; don't invent a new root.
- A new resource normally means the full vertical slice: model, DTO record, mapper, (repository),
  service interface + impl, controller. Modifying a field means touching each layer it crosses —
  entity, DTO (unless it's sensitive), mapper both directions, validation.
- **Persistence requested in a project without it?** Add the dependencies to `pom.xml` (snippet
  and properties in `references/configuration.md`) — versions come from the Boot parent, so
  don't hard-code them. Then convert models to JPA entities and add `JpaRepository` interfaces.
- **No persistence requested and none in the project?** Don't add JPA on your own. The service
  impl keeps data in an in-memory store (see `references/layers.md`, "Without persistence"),
  and mention in one line that JPA/PostgreSQL can be added on request.
- Finish with `./mvnw -q -DskipTests compile`.

## Architecture

```
{base}.app
├── {Artifact}Application.java
├── models/          JPA entities (or plain domain classes when there is no persistence)
├── dto/             records, one per resource, used for request AND response
├── mappers/         explicit Entity <-> DTO converters (@Component)
├── repositories/    interfaces extending JpaRepository<Entity, Long> (only with persistence)
├── services/        contracts (interfaces) — ProductService
│   └── impl/        implementations — ProductServiceImpl
├── controllers/     @RestController (REST) and, for monoliths, view @Controller
└── exceptions/      domain exceptions + @RestControllerAdvice
```

Responsibilities — the point of the layering is that each one can change without the others
noticing:

- **controller**: only exposes endpoints. Validates input with `@Valid`, delegates to the
  service, returns DTOs (`ResponseEntity<ProductDto>`). No repositories, no entities, no
  business rules here.
- **service**: business logic and transactions. Orchestrates repositories and converts between
  entities and DTOs through the mapper. Always an interface (the contract the controller depends
  on) plus an `Impl` class annotated `@Service`.
- **repository**: interfaces extending `JpaRepository`. Derived queries or `@Query` only; no
  implementations.
- **models**: entities. Never leave the service layer.
- **dto**: Java `record`s. The same record is used for request and response. It excludes
  sensitive and audit fields — `password`, `createdAt`/`created_at`, `updatedAt`/`updated_at`,
  `createAt`, `updateAt` — so they're never accepted from or leaked to a client. Validation
  annotations (`@NotBlank`, `@Size`, `@Positive`…) go on the record components.
- **mapper**: a class (not MapStruct) with `toDto(entity)`, `toEntity(dto)` and
  `updateEntity(entity, dto)`. Explicit code makes the excluded fields obvious and keeps the
  service free of field-by-field copying.

Use constructor injection (final fields, single constructor, no `@Autowired`). Code templates
for every layer are in `references/layers.md` — read it before writing the first class.

## Web UI (monolith with Spring MVC)

Thymeleaf templates with a shared layout and Tailwind CSS: `templates/layouts/base.html`,
`templates/fragments/header.html` (header + navbar), `templates/fragments/footer.html`, and pages
that plug their content into the layout's centered `<main>`. Use semantic `header`, `nav`,
`main`, `footer`. View controllers are `@Controller` classes named `*ViewController`, call the
same service interfaces as the REST controllers and pass DTOs to the model. Templates in
`references/thymeleaf-tailwind.md`.

## Running

Default command to start locally: `./mvnw -DskipTests spring-boot:run` (prefer the wrapper over a
global `mvn` so everyone uses the same Maven version). With persistence, PostgreSQL must be
reachable with the values in `application.properties`.

## CLAUDE.md registration

The workspace root `CLAUDE.md` should list this skill so future sessions know when to use it.
Create the file if it's missing; if it exists, add or update only these two sections and keep
the rest:

```markdown
## Available skills

- `spring-boot-best-practices` (`.claude/skills/spring-boot-best-practices/`): scaffolds Spring Boot
  projects with Spring Initializr (Java 21, Maven Wrapper, properties, jar) and adds layered
  controller/service/repository/model code with DTO records and Mapper classes.

## Skill trigger rules

- Use `spring-boot-best-practices` when asked to create a basic Spring Boot API or a Spring Web
  monolith, or to create, add or modify an entity, DTO, mapper, repository, service or controller.
- Persistence (Spring Data JPA, Hibernate, PostgreSQL) and Thymeleaf are added only on request.
- Run locally with `./mvnw -DskipTests spring-boot:run`.
```

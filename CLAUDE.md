# CLAUDE.md

Practice project for a Spring course on dependency injection: an invoice REST API (Spring Boot 4.2.1,
Java 21, Maven Wrapper) generated with the `spring-boot-best-practices` skill. No database: data lives
in memory. The user wants replies in Spanish.

## Available skills

- `spring-boot-best-practices` (`.claude/skills/spring-boot-best-practices/`): scaffolds Spring Boot
  projects with Spring Initializr (Java 21, Maven Wrapper, properties, jar) and adds layered
  controller/service/repository/model code with DTO records and Mapper classes.

## Skill trigger rules

- Use `spring-boot-best-practices` when asked to create a basic Spring Boot API or a Spring Web
  monolith, or to create, add or modify an entity, DTO, mapper, repository, service or controller.
- Persistence (Spring Data JPA, Hibernate, PostgreSQL) and Thymeleaf are added only on request.
- Run locally with `./mvnw -DskipTests spring-boot:run`.

## Commands

- Run: `./mvnw -DskipTests spring-boot:run` (API at `http://localhost:8080/api/invoices`, Swagger UI at `/swagger-ui.html`)
- Test: `./mvnw test`
- Compile only: `./mvnw -q -DskipTests compile`

## Project layout

Base package: `dev.didier.course.cloud.springboot._2springdi.app`
(`2-spring-di` normalized: lowercase, no hyphens, `_` prefix because it starts with a digit).

- `config/AppConfig`: three `@Bean List<Item>` beans: `officeItems` (3), `groceryItems` (8) and
  `schoolSuppliesItems` (10, read from `src/main/resources/data/school-supplies.json` with Jackson 3 `JsonMapper`).
  Each one is marked with the custom qualifier `@ItemCatalog(ItemCatalogType.X)`.
- `config/qualifiers/ItemCatalog` (annotation meta-annotated with `@Qualifier`) and `ItemCatalogType`
  (`OFFICE`, `GROCERY`, `SCHOOL_SUPPLIES`).
- `models/Customer`, `models/Invoice`: `@Component` singletons. `Invoice` receives `Customer`,
  `${invoice.description}` and `@ItemCatalog(ItemCatalogType.SCHOOL_SUPPLIES) List<Item>` by constructor.
- `models/Item`: immutable plain object (not a bean). `update(...)` returns a copy that keeps
  `createdAt` and sets `updatedAt`.
- `services/InvoiceService` + `services/impl/InvoiceServiceImpl`: the only shared mutable state
  (`ConcurrentHashMap` + `AtomicLong`), seeded from `Invoice.getItems()`.
- `interceptors/ResponseTimeInterceptor` (registered in `config/WebConfig` on `/api/**`, excluding `/api/res/text`): logs each
  request's duration and warns above `app.response-time.threshold-ms` (default 500). The start time lives
  in a request attribute, never in a field, because the interceptor is a shared singleton.
  `interceptors/ResponseTimeBodyAdvice` (`ResponseBodyAdvice`) reads that attribute and adds
  `"responseTimeMs"` to every JSON object response (DTOs via `JsonMapper.valueToTree`, `ProblemDetail` via
  `setProperty`), so the DTO records don't carry that field. The duration is computed once
  (`ResponseTimeInterceptor.elapsedMs`, cached in a request attribute) so the JSON and the log show the same value.
- `controllers/ApiFailController` (`/api/fail`): one GET returning `MessageDto`.
- `controllers/ResController` (`/api/res`): three GETs that always return a JSON object: `/text`
  (`MessageDto`), `/list` (`CitiesDto`) and `/weather?city=` (`WeatherDto`). It uses
  `services/WeatherService` + `impl/WeatherServiceImpl` (5 immutable sample cities).
- `mappers/InvoiceMapper`, `dto/*Dto` records, `controllers/InvoiceController`,
  `exceptions/` (`ProblemDetail` for 400 and 404).

## Conventions for this project

- Constructor injection only (final fields, no `@Autowired`).
- Singleton beans must stay stateless or immutable. Never expose a bean from a controller: return a
  new DTO `record`. If shared state is unavoidable, keep it in the service and make it thread-safe.
- When several beans share a type, choose one at the injection point. For item catalogs, use the
  custom qualifier `@ItemCatalog(ItemCatalogType.X)` (add a new enum value for a new catalog), not
  `@Qualifier("name")`. Use `@Primary` only for a true app-wide default.
- Endpoints always return a JSON object (wrap plain text or lists in a DTO record), never a bare
  `String` or `List`, so every response gets `responseTimeMs` and can grow without breaking clients.
- DTOs exclude `password`, `createdAt` and `updatedAt` (the timestamps live only in the model).
- Spring Boot 4 uses Jackson 3: import from `tools.jackson.*`, not `com.fasterxml.jackson.*`.
- Spring Boot reads `application.properties` as ISO-8859-1 and it can't change its own encoding. Put
  texts with accents in `src/main/resources/invoice.properties`, imported as UTF-8 with
  `spring.config.import=classpath:invoice.properties[encoding=UTF-8]` (a Spring Boot 4 file hint).
  Don't use `\uXXXX` escapes.
- Keep `README.md` (in Spanish) up to date when the project changes.

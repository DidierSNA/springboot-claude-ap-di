# CLAUDE.md

Practice project for a Spring course on dependency injection: an invoice REST API (Spring Boot 4.2.1,
Java 21, Maven Wrapper) generated with the `spring-boot-best-practices` skill, plus examples of a
`HandlerInterceptor`, JSON response shapes and `@RestControllerAdvice` error handling. No database:
data lives in memory. The user wants replies in Spanish.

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
- Run on another port: `./mvnw -DskipTests spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`
- Test: `./mvnw test` (18 tests)
- Compile only: `./mvnw -q -DskipTests compile`

## Project layout

Base package: `dev.didier.course.cloud.springboot._2springdi.app`
(`2-spring-di` normalized: lowercase, no hyphens, `_` prefix because it starts with a digit).

- `config/AppConfig`: three `@Bean List<Item>` beans: `officeItems` (3), `groceryItems` (8) and
  `schoolSuppliesItems` (10, read from `src/main/resources/data/school-supplies.json` with Jackson 3 `JsonMapper`).
  Each one is marked with the custom qualifier `@ItemCatalog(ItemCatalogType.X)`.
- `config/qualifiers/ItemCatalog` (annotation meta-annotated with `@Qualifier`) and `ItemCatalogType`
  (`OFFICE`, `GROCERY`, `SCHOOL_SUPPLIES`).
- `config/WebConfig` (`WebMvcConfigurer`): registers `ResponseTimeInterceptor` on `/api/**`, excluding `/api/res/text`.
- `models/Customer`, `models/Invoice`: `@Component` singletons. `Invoice` receives `Customer`,
  `${invoice.description}` and `@ItemCatalog(ItemCatalogType.SCHOOL_SUPPLIES) List<Item>` by constructor.
- `models/Item`: immutable plain object (not a bean). `update(...)` returns a copy that keeps
  `createdAt` and sets `updatedAt`.
- `services/InvoiceService` + `impl/InvoiceServiceImpl`: the only shared mutable state
  (`ConcurrentHashMap` + `AtomicLong`), seeded from `Invoice.getItems()`.
- `services/WeatherService` + `impl/WeatherServiceImpl`: 5 immutable sample cities.
- `mappers/InvoiceMapper`: model <-> DTO for the invoice.
- `dto/`: records `CustomerDto`, `InvoiceDto`, `ItemDto`, `MessageDto`, `CitiesDto`, `WeatherDto`,
  `DivisionDto`, `ErrorDto` (ProblemDetail's fields `type`, `title`, `status`, `detail`, `instance` plus `date`).
- Controllers:
  - `InvoiceController` (`/api/invoices`): invoice and item CRUD.
  - `ResController` (`/api/res`): `/text` (`MessageDto`), `/list` (`CitiesDto`), `/weather?city=` (`WeatherDto`).
  - `ApiFailController` (`/api/fail?dividend=&divisor=`): integer division returning `DivisionDto`. It
    catches nothing on purpose: `divisor=0` throws `ArithmeticException`.
  - `AdviceController` (`@RestControllerAdvice`): `ArithmeticException` → 500 and
    `MethodArgumentTypeMismatchException` (e.g. `divisor=2x`) → 400, both as `ErrorDto` via `ResponseEntity`.
    A missing parameter (`MissingServletRequestParameterException`) is not handled yet.
- `exceptions/`: `ResourceNotFoundException` and `GlobalExceptionHandler` (`ProblemDetail` for 404 and
  `@Valid` 400).
- `interceptors/ResponseTimeInterceptor`: logs each request's duration and warns above
  `app.response-time.threshold-ms` (default 500); logs uncaught exceptions as `ERROR ... -> 500` (in
  `afterCompletion` the status is still 200). The start time lives in a request attribute, never in a
  field, because the interceptor is a shared singleton.
- `interceptors/ResponseTimeBodyAdvice` (`ResponseBodyAdvice`): adds `"responseTimeMs"` to JSON object
  responses (DTOs via `JsonMapper.valueToTree`, `ProblemDetail` via `setProperty`), so the records don't
  carry that field. The duration is computed once (`ResponseTimeInterceptor.elapsedMs`, cached in a
  request attribute) so the JSON and the log show the same value.

## Conventions for this project

- Constructor injection only (final fields, no `@Autowired`).
- Singleton beans must stay stateless or immutable. Never expose a bean from a controller: return a
  new DTO `record`. If shared state is unavoidable, keep it in the service and make it thread-safe.
- When several beans share a type, choose one at the injection point. For item catalogs, use the
  custom qualifier `@ItemCatalog(ItemCatalogType.X)` (add a new enum value for a new catalog), not
  `@Qualifier("name")`. Use `@Primary` only for a true app-wide default.
- Endpoints always return a JSON object (wrap plain text or lists in a DTO record), never a bare
  `String` or `List`, so every response gets `responseTimeMs` and can grow without breaking clients.
- Errors returned by `AdviceController` use `ErrorDto` with `ResponseEntity.status(...)`: client
  mistakes are 400, server failures are 500. Catch Spring's wrapper exceptions (e.g.
  `MethodArgumentTypeMismatchException`), not low-level ones like `NumberFormatException`. Never return
  stack traces to the client.
- DTOs exclude `password`, `createdAt` and `updatedAt` (the timestamps live only in the model).
- Spring Boot 4 uses Jackson 3: import from `tools.jackson.*`, not `com.fasterxml.jackson.*`.
- Spring Boot reads `application.properties` as ISO-8859-1 and it can't change its own encoding. Put
  texts with accents in `src/main/resources/invoice.properties`, imported as UTF-8 with
  `spring.config.import=classpath:invoice.properties[encoding=UTF-8]` (a Spring Boot 4 file hint).
  Don't use `\uXXXX` escapes.
- Keep `README.md` (in Spanish) up to date when the project changes.
- To try the running app, check the port first (`lsof -nP -iTCP:8080 -sTCP:LISTEN`). The user often
  has the app running on 8080: test on a free port (8081) and only stop processes you started.
- Update `CLAUDE.md` and the README changelog after each change; keep the test count current.

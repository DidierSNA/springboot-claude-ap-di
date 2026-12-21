# Configuration

## application.properties — base (always)

```properties
spring.application.name={artifactId}
server.port=8080

# OpenAPI / Swagger UI (springdoc)
springdoc.api-docs.path=/v3/api-docs
springdoc.swagger-ui.path=/swagger-ui.html

# Actuator
management.endpoints.web.exposure.include=health,info
management.endpoint.health.show-details=when-authorized
```

## application.properties — persistence block (only with JPA/PostgreSQL)

Credentials come from environment variables with local defaults, so nothing secret is committed.

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/{dbname}}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

`{dbname}` = the artifactId in snake_case with no leading digit (e.g. `spring_di`), unless the user names one.
`open-in-view=false` keeps lazy loading inside the service's transaction, which is where the
mapper runs.

## application.properties — Thymeleaf block (only for web monoliths)

```properties
spring.thymeleaf.cache=false
```

## Adding persistence to an existing project

Add to `<dependencies>` in `pom.xml` (no `<version>`: the Spring Boot parent manages them):

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa-test</artifactId>
    <scope>test</scope>
</dependency>
```

To double-check what Initializr would generate for the project's Boot version:

```bash
curl -s https://start.spring.io/pom.xml -d type=maven-project -d bootVersion=<version> \
  -d javaVersion=21 -d dependencies=data-jpa,postgresql | grep -A3 '<artifactId>'
```

Then add the persistence block above to `application.properties`, convert the model classes into
entities, add `JpaRepository` interfaces, and swap any in-memory store in the service impls for
the repository.

## Adding Thymeleaf to an existing project

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>
```

## Spring Boot 4 notes

- The `web` Initializr id maps to `spring-boot-starter-webmvc`.
- Jakarta namespaces: `jakarta.persistence.*`, `jakarta.validation.*`.
- Jackson 3 (`tools.jackson.*` packages) is the default. Only matters if you write custom
  (de)serializers.
- Error bodies: return `ProblemDetail` from a `@RestControllerAdvice`.

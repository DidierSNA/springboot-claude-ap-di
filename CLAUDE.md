# CLAUDE.md

## Available skills

- `spring-boot-best-practices` (`.claude/skills/spring-boot-best-practices/`): scaffolds Spring Boot
  projects with Spring Initializr (Java 21, Maven Wrapper, properties, jar) and adds layered
  controller/service/repository/model code with DTO records and Mapper classes.

## Skill trigger rules

- Use `spring-boot-best-practices` when asked to create a basic Spring Boot API or a Spring Web
  monolith, or to create, add or modify an entity, DTO, mapper, repository, service or controller.
- Persistence (Spring Data JPA, Hibernate, PostgreSQL) and Thymeleaf are added only on request.
- Run locally with `./mvnw -DskipTests spring-boot:run`.

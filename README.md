# 2-spring-di

Workspace del curso de Spring con el skill de Claude Code **`spring-boot-best-practices`**.
El skill genera proyectos Spring Boot con una estructura en capas y convenciones fijas, y añade
o modifica entities, DTOs, mappers, repositories, services y controllers siguiendo esas mismas reglas.

> Estado: el skill está creado y el script de generación se probó (genera y compila).
> Todavía no se han ejecutado los casos de prueba de `evals/` con y sin el skill.

---

## Contenido del workspace

```
2-spring-di/
├── CLAUDE.md                                  # registro del skill y reglas de activación
├── README.md                                  # este archivo
├── .gitignore                                 # secretos, builds, IDEs y resultados de pruebas fuera de Git
└── .claude/skills/spring-boot-best-practices/
    ├── SKILL.md                               # instrucciones principales del skill
    ├── scripts/
    │   └── create_project.sh                  # genera el proyecto con start.spring.io
    ├── references/
    │   ├── configuration.md                   # application.properties, JPA/PostgreSQL y Thymeleaf bajo demanda
    │   ├── layers.md                          # plantillas de cada capa (entity, DTO, mapper, repo, service, controller, excepciones)
    │   └── thymeleaf-tailwind.md              # layout base, fragmentos y vistas con Tailwind
    └── evals/                                 # casos de prueba del skill
        ├── api-basica-sin-persistencia/
        ├── api-clientes-postgres/
        └── monolito-blog-thymeleaf/
```

---

## Cuándo se activa el skill

- Cuando se pide crear una **API básica con Spring Boot** o un **monolito con Spring Web**.
- Cuando se pide **crear, agregar o modificar** un entity, DTO, mapper, repository, service o
  controller de Spring, incluidas las vistas Thymeleaf o la persistencia con JPA/PostgreSQL.

Estas reglas también están en `CLAUDE.md` (secciones *Available skills* y *Skill trigger rules*).

Ejemplos de peticiones:

- "crea una API básica con spring boot para gestionar productos"
- "agrega la entidad Categoria con su repository, service y controller"
- "hazme un monolito spring web para un blog con vistas thymeleaf"

---

## Convenciones del proyecto generado

| Configuración | Valor |
|---|---|
| Generador | Spring Initializr oficial: https://start.spring.io |
| Build | Maven con Maven Wrapper (`.mvn/`, `./mvnw`, `./mvnw.cmd`) |
| Java | 21 |
| Spring Boot | la versión estable más reciente ≥ 4.1.2 (hoy, 4.2.1) |
| Packaging | jar |
| Configuración | `application.properties` (no YAML) |
| groupId | `dev.didier.course.cloud.springboot` |
| artifactId / nombre | el nombre del directorio del workspace |
| Package base | `dev.didier.course.cloud.springboot.{artifactId}.app` |
| Dependencias base | web, validation, springdoc-openapi (OpenAPI UI), devtools, actuator |
| Solo bajo demanda | Spring Data JPA + Hibernate + PostgreSQL; Thymeleaf |

### Nombre del package

El artifactId es un nombre de directorio y puede no ser válido en Java. Para formar el package se
pasa a minúsculas, se quitan los caracteres que no sean letras o números, y se antepone `_` si
empieza con un número:

- `mi-tienda` → `dev.didier.course.cloud.springboot.mitienda.app`
- `2-spring-di` → `dev.didier.course.cloud.springboot._2springdi.app`

### Persistencia solo bajo demanda

Un proyecto nuevo **no** incluye Spring Data JPA, Hibernate ni PostgreSQL. Se añaden solo cuando
la petición menciona JPA, Hibernate, una base de datos o PostgreSQL, ya sea al crear el proyecto o
después (el skill agrega las dependencias al `pom.xml` sin versiones, porque las gestiona el parent
de Spring Boot). Sin persistencia, los services guardan los datos en memoria y mantienen el mismo
contrato. Así, añadir la base de datos después solo cambia el model, el repository y la implementación del service.

---

## Arquitectura en capas

```
dev.didier.course.cloud.springboot.{artifactId}.app
├── {Artifact}Application.java
├── models/          entities JPA (o clases simples si no hay persistencia)
├── dto/             records usados como request y response
├── mappers/         conversión explícita Entity <-> DTO
├── repositories/    interfaces que extienden JpaRepository (solo con persistencia)
├── services/        contratos (interfaces)
│   └── impl/        implementaciones (@Service)
├── controllers/     @RestController y, en monolitos, @Controller de vistas
└── exceptions/      excepciones de dominio + @RestControllerAdvice (ProblemDetail)
```

| Capa | Responsabilidad |
|---|---|
| **controller** | Solo expone endpoints REST, valida la entrada con `@Valid`, delega al service y devuelve DTOs. |
| **service** | Lógica de negocio y transacciones; organiza los repositories y convierte entre entity y DTO con el mapper. Siempre interfaz + clase `Impl`. |
| **repository** | Interfaces que extienden `JpaRepository`. |
| **model** | Entities JPA. No salen de la capa de servicio. |
| **dto** | `record`; el mismo para request y response. Excluye campos sensibles y de auditoría: `password`, `created_at`/`createdAt`, `updated_at`/`updatedAt`, `create_at`/`createAt`, `update_at`/`updateAt`. |
| **mapper** | Clase `@Component` con `toDto(entity)`, `toEntity(dto)` y `updateEntity(entity, dto)`. |

La inyección de dependencias es por constructor (campos `final`, sin `@Autowired`).

---

## Interfaz web (monolito con Thymeleaf)

Cuando se pide un monolito con vistas, se añade Thymeleaf con un layout reutilizable y Tailwind CSS
cargado desde CDN (sin Node):

```
src/main/resources/templates/
├── layouts/base.html          # estructura con <header>, <main> centrado y <footer>
├── fragments/header.html      # header + <nav>
├── fragments/footer.html
└── {recurso}/list.html, form.html …
```

Las vistas las atienden controllers `*ViewController`, que usan los mismos services que la API REST
y pasan DTOs al modelo.

---

## Uso

### Crear un proyecto

Pídeselo a Claude ("crea una API básica con spring boot…") o ejecuta el script directamente desde
la raíz del workspace:

```bash
bash .claude/skills/spring-boot-best-practices/scripts/create_project.sh [--jpa] [--web-ui]
```

| Opción | Efecto |
|---|---|
| `--jpa` | añade Spring Data JPA + PostgreSQL |
| `--web-ui` | añade Thymeleaf |
| `--target DIR` | directorio destino (por defecto, el actual) |
| `--boot VER` | fuerza una versión de Spring Boot |
| `--extra-deps a,b` | dependencias adicionales de Initializr |

El script consulta start.spring.io para obtener la versión estable más reciente de Spring Boot y
comprobar que Java 21 está disponible. Después descarga el proyecto, lo extrae en el workspace
**sin sobrescribir** archivos que ya existan (`CLAUDE.md`, `README.md`, `.gitignore`, `.claude/`), hace ejecutable
`./mvnw`, crea los packages de las capas y avisa si el JDK local es más antiguo que el requerido.

### Ejecutar en local

```bash
./mvnw -DskipTests spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

Con persistencia, PostgreSQL debe estar accesible. La conexión se configura con las variables
`DB_URL`, `DB_USERNAME` y `DB_PASSWORD`; si no están definidas, se usan los valores por defecto de
`application.properties`.

---

## Registro de cambios

1. **Creación del skill** `spring-boot-best-practices` en `.claude/skills/` con `SKILL.md`, el script
   de generación y las referencias de configuración, capas y Thymeleaf.
2. **Verificación con start.spring.io**: la versión estable más reciente es Spring Boot 4.2.1, y todas
   las dependencias pedidas están disponibles.
3. **Persistencia bajo demanda**: JPA, Hibernate y PostgreSQL dejaron de ser dependencias base; se
   añaden con `--jpa` o cuando la petición lo pide.
4. **Java 25 → 21**: cambio en el script, `SKILL.md`, las referencias, `CLAUDE.md` y los casos de prueba.
   El proyecto generado compila con el JDK 21 local.
5. **groupId y package base**: de `com.andres.course.claude.springboot` a
   `dev.didier.course.cloud.springboot`. Se verificó que un proyecto generado compila.
6. **`CLAUDE.md`** creado con las secciones *Available skills* y *Skill trigger rules*.
7. **Casos de prueba** en `evals/`: API sin persistencia, API de clientes con PostgreSQL y monolito de
   blog con Thymeleaf. Todavía no se han ejecutado.
8. **`.gitignore`** con secretos (`.env`, claves, `application-local.properties`), ajustes locales de
   Claude Code, resultados de pruebas del skill, Maven/`target/`, IDEs, logs y archivos del sistema.
   Incluye las reglas del `.gitignore` de Spring Initializr, porque el script no sobrescribe este archivo.

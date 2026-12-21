# 2-spring-di

Workspace del curso de Spring con el skill de Claude Code **`spring-boot-best-practices`**.
El skill genera proyectos Spring Boot con una estructura en capas y convenciones fijas, y añade
o modifica entities, DTOs, mappers, repositories, services y controllers siguiendo esas mismas reglas.

Además contiene el **proyecto de práctica de inyección de dependencias** generado con ese skill: una
API de facturas con `Customer`, `Invoice` e `Item`, que muestra la inyección por constructor, los
beans singleton, `@Bean` con `@Qualifier`, y cómo mantener seguro el estado compartido.

> Estado: el proyecto compila, arranca y sus 6 tests pasan. Los casos de prueba del skill
> (`evals/`) todavía no se han ejecutado con y sin el skill.

---

## Contenido del workspace

```
2-spring-di/
├── CLAUDE.md                                  # registro del skill y reglas de activación
├── README.md                                  # este archivo
├── .gitignore                                 # secretos, builds, IDEs y resultados de pruebas fuera de Git
├── pom.xml, mvnw, mvnw.cmd, .mvn/             # proyecto Maven generado con Spring Initializr
├── src/                                       # código del proyecto (ver "Proyecto de inyección de dependencias")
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

## Proyecto de inyección de dependencias

API REST sin base de datos (los datos viven en memoria) que sirve para practicar cómo Spring crea
e inyecta beans.

### Estructura

```
src/main/java/dev/didier/course/cloud/springboot/_2springdi/app/
├── Application.java
├── config/AppConfig.java              # @Bean List<Item>: officeItems (3), groceryItems (8) y schoolSuppliesItems (10, desde JSON)
├── config/qualifiers/                 # calificador propio @ItemCatalog + enum ItemCatalogType
├── models/
│   ├── Customer.java                  # @Component; nombre y apellido desde invoice.properties
│   ├── Invoice.java                   # @Component; recibe Customer, la descripción y @ItemCatalog(SCHOOL_SUPPLIES)
│   └── Item.java                      # objeto inmutable: name, price, quantity, createdAt, updatedAt, total
├── dto/                               # records: CustomerDto, InvoiceDto, ItemDto
├── mappers/InvoiceMapper.java         # modelos <-> DTO
├── services/InvoiceService.java       # contrato del que depende el controller
├── services/impl/InvoiceServiceImpl.java
├── controllers/InvoiceController.java
├── exceptions/                        # ResourceNotFoundException + GlobalExceptionHandler (ProblemDetail)
└── repositories/                      # vacío hasta que se añada persistencia
```

Cadena de inyección (todo por constructor, sin `@Autowired`):

```
Customer ─┐
AppConfig.schoolSuppliesItems ─┼─► Invoice ─► InvoiceServiceImpl ─► InvoiceController ─► cliente (InvoiceDto nuevo)
invoice.description ────┘                ▲
                          InvoiceMapper ─┘
```

### Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/invoices` | Factura con cliente, ítems y total |
| `GET` | `/api/invoices/items/{id}` | Un ítem |
| `POST` | `/api/invoices/items` | Crea un ítem (201) |
| `PUT` | `/api/invoices/items/{id}` | Actualiza un ítem (200) |
| `DELETE` | `/api/invoices/items/{id}` | Borra un ítem (204) |

Body de `POST`/`PUT`:

```json
{ "name": "Yogur natural x4", "price": 2.40, "quantity": 2 }
```

Los datos inválidos devuelven 400 con el error de cada campo; un id inexistente devuelve 404.
`createdAt` y `updatedAt` se guardan en el modelo, pero no salen en la API, por la regla de los DTOs.

### Conceptos que muestra

- **Singleton por defecto:** existe una sola instancia de cada bean (`Customer`, `Invoice`, el
  service y el controller), compartida por todas las peticiones. Cada petición corre en su propio hilo
  de Tomcat. `SingletonScopeTests` lo comprueba.
- **Beans sin estado y DTOs inmutables:** el controller nunca recibe los beans. El service devuelve un
  `record` nuevo en cada llamada, así que nadie puede modificar el estado compartido desde fuera.
- **Estado compartido seguro:** crear y actualizar ítems necesita estado. Ese estado está en un solo
  sitio, `InvoiceServiceImpl`, con `ConcurrentHashMap` (seguro entre hilos), `AtomicLong` (ids únicos)
  e `Item` inmutable (actualizar crea una copia que conserva `createdAt` y fija `updatedAt`). Un test
  lanza 200 altas desde 16 hilos y comprueba que no se repite ningún id ni se pierde ningún ítem.
- **Bean desde un recurso JSON:** `schoolSuppliesItems` lee `src/main/resources/data/school-supplies.json`
  (10 útiles escolares). Spring inyecta en el método `@Bean` el archivo (`@Value("classpath:...")` como
  `Resource`), el `JsonMapper` de Jackson 3 y el `InvoiceMapper`. Los ids se asignan por orden.
- **Calificador personalizado `@ItemCatalog`:** hay tres beans `List<Item>`. Cada `@Bean` se marca con
  `@ItemCatalog(ItemCatalogType.OFFICE | GROCERY | SCHOOL_SUPPLIES)`, e `Invoice` elige con
  `@ItemCatalog(ItemCatalogType.SCHOOL_SUPPLIES)`. La anotación está meta-anotada con `@Qualifier`, así
  que Spring compara también el valor del enum. A diferencia de `@Qualifier("texto")`, un valor mal
  escrito no compila, y renombrar el método `@Bean` no rompe nada.
- **Por qué un calificador y no `@Primary`:** la elección se hace en el punto de inyección, porque las listas no son intercambiables y
  así la elección es explícita y local. `@Primary` queda para cuando hay una implementación por
  defecto global y otras son casos especiales.

### Tests

```bash
./mvnw test
```

| Test | Qué comprueba |
|---|---|
| `ApplicationTests` | El contexto de Spring arranca |
| `ItemCatalogTests` | Cada valor del enum inyecta su catálogo (3, 8 y 10 ítems) |
| `SingletonScopeTests` | Los beans son singleton y cada llamada al service devuelve una copia distinta |
| `InvoiceServiceTests` | Se inyectan los 10 útiles escolares del JSON, la actualización es inmutable, y las altas concurrentes son seguras |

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

- Factura: http://localhost:8080/api/invoices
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
9. **Proyecto base** generado con el skill en este workspace: Spring Boot 4.2.1 y Java 21, sin persistencia.
10. **`Customer` e `Invoice`** como `@Component`, con `Customer` inyectado en `Invoice` por constructor
    y valores desde `application.properties`. Sustituyen al ejemplo `Product`.
11. **`InvoiceService`** (interfaz + impl), DTOs `record` e `InvoiceMapper`, para que el controller no
    dependa de los beans.
12. **Ítems de factura** inmutables, con CRUD seguro entre hilos, validación, y errores 400 y 404.
13. **Dos listas `@Bean`** (`techItems`, `groceryItems`); la factura usa los 8 productos de
    supermercado mediante `@Qualifier`.
14. **Útiles escolares desde JSON:** `data/school-supplies.json` con 10 ítems, leído por el bean
    `schoolSuppliesItems`. La factura lo usa mediante `@Qualifier`.
15. **Calificador propio `@ItemCatalog`** con el enum `ItemCatalogType` (`OFFICE`, `GROCERY`,
    `SCHOOL_SUPPLIES`). Reemplaza a `@Qualifier("...")`, y `techItems` pasa a llamarse `officeItems`.
16. **Textos con tildes en UTF-8:** `customer.*` e `invoice.description` pasan a `invoice.properties`,
    importado con `spring.config.import=classpath:invoice.properties[encoding=UTF-8]`.
    `application.properties` se lee siempre como ISO-8859-1, y la pista `[encoding=...]` de Spring
    Boot 4 permite escribir tildes sin códigos `\uXXXX`.

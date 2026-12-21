# Layer templates

Example resource: `Product`. `{base}` = `dev.didier.course.cloud.springboot.{segment}.app`.
Adapt names and fields to the user's domain; keep the shape.

## Contents
1. Model (JPA entity)
2. DTO record
3. Mapper
4. Repository
5. Service contract + implementation
6. REST controller
7. Exceptions + global handler
8. Without persistence (in-memory store)

---

## 1. Model — `models/Product.java`

Audit and sensitive fields live only here, never in the DTO.

```java
package {base}.models;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() { this.createdAt = LocalDateTime.now(); }

    @PreUpdate
    void preUpdate() { this.updatedAt = LocalDateTime.now(); }

    // getters and setters for every field
}
```

## 2. DTO — `dto/ProductDto.java`

One record for request and response. `id` is ignored on create and filled on response.

```java
package {base}.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductDto(
        Long id,
        @NotBlank @Size(max = 120) String name,
        @Size(max = 500) String description,
        @NotNull @Positive BigDecimal price) {
}
```

## 3. Mapper — `mappers/ProductMapper.java`

```java
package {base}.mappers;

import {base}.dto.ProductDto;
import {base}.models.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductDto toDto(Product entity) {
        if (entity == null) return null;
        return new ProductDto(entity.getId(), entity.getName(),
                entity.getDescription(), entity.getPrice());
    }

    /** New entity from a DTO. The id is not copied, so it's always assigned by the database. */
    public Product toEntity(ProductDto dto) {
        if (dto == null) return null;
        Product entity = new Product();
        updateEntity(entity, dto);
        return entity;
    }

    /** Copies the editable fields onto an existing entity (used by update). */
    public void updateEntity(Product entity, ProductDto dto) {
        entity.setName(dto.name());
        entity.setDescription(dto.description());
        entity.setPrice(dto.price());
    }
}
```

## 4. Repository — `repositories/ProductRepository.java`

```java
package {base}.repositories;

import {base}.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsByNameIgnoreCase(String name);
}
```

## 5. Service

`services/ProductService.java`:

```java
package {base}.services;

import {base}.dto.ProductDto;
import java.util.List;

public interface ProductService {
    List<ProductDto> findAll();
    ProductDto findById(Long id);
    ProductDto create(ProductDto dto);
    ProductDto update(Long id, ProductDto dto);
    void delete(Long id);
}
```

`services/impl/ProductServiceImpl.java`:

```java
package {base}.services.impl;

import {base}.dto.ProductDto;
import {base}.exceptions.ResourceNotFoundException;
import {base}.mappers.ProductMapper;
import {base}.models.Product;
import {base}.repositories.ProductRepository;
import {base}.services.ProductService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;
    private final ProductMapper mapper;

    public ProductServiceImpl(ProductRepository repository, ProductMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<ProductDto> findAll() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    @Override
    public ProductDto findById(Long id) {
        return mapper.toDto(getOrThrow(id));
    }

    @Override
    @Transactional
    public ProductDto create(ProductDto dto) {
        return mapper.toDto(repository.save(mapper.toEntity(dto)));
    }

    @Override
    @Transactional
    public ProductDto update(Long id, ProductDto dto) {
        Product entity = getOrThrow(id);
        mapper.updateEntity(entity, dto);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Product getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }
}
```

## 6. REST controller — `controllers/ProductController.java`

```java
package {base}.controllers;

import {base}.dto.ProductDto;
import {base}.services.ProductService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ProductDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<ProductDto> create(@Valid @RequestBody ProductDto dto) {
        ProductDto created = service.create(dto);
        return ResponseEntity.created(URI.create("/api/products/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public ProductDto update(@PathVariable Long id, @Valid @RequestBody ProductDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
```

## 7. Exceptions

`exceptions/ResourceNotFoundException.java`:

```java
package {base}.exceptions;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " with id " + id + " not found");
    }
}
```

`exceptions/GlobalExceptionHandler.java` (applies to REST controllers; RFC 9457 bodies):

```java
package {base}.exceptions;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(annotations = org.springframework.web.bind.annotation.RestController.class)
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed");
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        problem.setProperty("errors", errors);
        return problem;
    }
}
```

## 8. Without persistence (in-memory store)

When JPA isn't on the classpath, keep the same layers and the same service contract so that
adding persistence later only touches the model, the repository and the impl:

- `models/Product.java` is a plain class (no JPA annotations, no `@PrePersist`; set
  `createdAt` in the service).
- Skip `repositories/` code (leave the package empty).
- The impl stores data in memory:

```java
@Service
public class ProductServiceImpl implements ProductService {

    private final Map<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();
    private final ProductMapper mapper;

    public ProductServiceImpl(ProductMapper mapper) { this.mapper = mapper; }

    @Override
    public ProductDto create(ProductDto dto) {
        Product entity = mapper.toEntity(dto);
        entity.setId(sequence.incrementAndGet());
        entity.setCreatedAt(LocalDateTime.now());
        store.put(entity.getId(), entity);
        return mapper.toDto(entity);
    }
    // findAll / findById / update / delete over `store`, throwing ResourceNotFoundException
}
```

package dev.didier.course.cloud.springboot._2springdi.app.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Request y response de un ítem. Por la regla del proyecto, excluye createdAt y updatedAt.
 * El id se ignora en las peticiones de entrada (lo asigna el service).
 */
public record ItemDto(
        Long id,
        @NotBlank @Size(max = 120) String name,
        @NotNull @Positive BigDecimal price,
        @NotNull @Min(1) Integer quantity) {
}

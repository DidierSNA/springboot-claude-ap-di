package dev.didier.course.cloud.springboot._2springdi.app.config;

import dev.didier.course.cloud.springboot._2springdi.app.config.qualifiers.ItemCatalog;
import dev.didier.course.cloud.springboot._2springdi.app.config.qualifiers.ItemCatalogType;
import dev.didier.course.cloud.springboot._2springdi.app.dto.ItemDto;
import dev.didier.course.cloud.springboot._2springdi.app.mappers.InvoiceMapper;
import dev.didier.course.cloud.springboot._2springdi.app.models.Item;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Configuración de beans con @Bean. Hay TRES beans del mismo tipo (List<Item>); cada uno lleva
 * nuestro calificador @ItemCatalog con un valor del enum ItemCatalogType, y quien los inyecte
 * elige con ese mismo calificador. Ya no dependemos del nombre del método.
 */
@Configuration
public class AppConfig {

    /** Productos de oficina e informática, definidos en código. */
    @Bean
    @ItemCatalog(ItemCatalogType.OFFICE)
    public List<Item> officeItems() {
        return List.of(
                Item.create(1L, "Teclado mecánico", new BigDecimal("49.90"), 1),
                Item.create(2L, "Mouse inalámbrico", new BigDecimal("19.99"), 2),
                Item.create(3L, "Monitor 24\"", new BigDecimal("159.00"), 1));
    }

    /** Productos de supermercado, definidos en código. */
    @Bean
    @ItemCatalog(ItemCatalogType.GROCERY)
    public List<Item> groceryItems() {
        return List.of(
                Item.create(1L, "Leche entera 1 L", new BigDecimal("1.25"), 6),
                Item.create(2L, "Pan de molde", new BigDecimal("2.10"), 1),
                Item.create(3L, "Huevos (docena)", new BigDecimal("3.40"), 1),
                Item.create(4L, "Arroz 1 kg", new BigDecimal("1.60"), 2),
                Item.create(5L, "Manzanas 1 kg", new BigDecimal("2.30"), 1),
                Item.create(6L, "Aceite de oliva 1 L", new BigDecimal("8.95"), 1),
                Item.create(7L, "Café molido 250 g", new BigDecimal("4.75"), 1),
                Item.create(8L, "Detergente líquido 3 L", new BigDecimal("6.50"), 1));
    }

    /**
     * Útiles escolares leídos de un recurso JSON (src/main/resources/data/school-supplies.json).
     * Spring inyecta en los parámetros del método:
     *  - el archivo, con @Value("classpath:...") convertido en Resource,
     *  - el JsonMapper de Jackson 3 que autoconfigura Spring Boot,
     *  - nuestro InvoiceMapper, para convertir cada ItemDto en Item.
     * Los ids se asignan por orden (1..n) porque el JSON no los trae.
     */
    @Bean
    @ItemCatalog(ItemCatalogType.SCHOOL_SUPPLIES)
    public List<Item> schoolSuppliesItems(
            @Value("classpath:data/school-supplies.json") Resource resource,
            JsonMapper jsonMapper,
            InvoiceMapper mapper) {
        try (InputStream in = resource.getInputStream()) {
            List<ItemDto> dtos = jsonMapper.readValue(in, new TypeReference<List<ItemDto>>() { });
            return IntStream.range(0, dtos.size())
                    .mapToObj(i -> mapper.toEntity((long) i + 1, dtos.get(i)))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + resource.getDescription(), e);
        }
    }
}

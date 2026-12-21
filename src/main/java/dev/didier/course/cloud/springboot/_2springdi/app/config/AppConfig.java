package dev.didier.course.cloud.springboot._2springdi.app.config;

import dev.didier.course.cloud.springboot._2springdi.app.models.Item;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de beans con @Bean. Hay DOS beans del mismo tipo (List<Item>), así que quien
 * los inyecte debe decir cuál quiere con @Qualifier("nombreDelBean"). El nombre del bean es el
 * nombre del método.
 */
@Configuration
public class AppConfig {

    /** Productos de informática. */
    @Bean
    public List<Item> techItems() {
        return List.of(
                Item.create(1L, "Teclado mecánico", new BigDecimal("49.90"), 1),
                Item.create(2L, "Mouse inalámbrico", new BigDecimal("19.99"), 2),
                Item.create(3L, "Monitor 24\"", new BigDecimal("159.00"), 1));
    }

    /** Productos de supermercado: la lista que usa la factura. */
    @Bean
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
}

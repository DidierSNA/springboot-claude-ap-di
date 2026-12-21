package dev.didier.course.cloud.springboot._2springdi.app.models;

import dev.didier.course.cloud.springboot._2springdi.app.config.qualifiers.ItemCatalog;
import dev.didier.course.cloud.springboot._2springdi.app.config.qualifiers.ItemCatalogType;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Componente de Spring que depende de Customer y de un catálogo de ítems.
 * El catálogo se elige con nuestro calificador @ItemCatalog y el enum ItemCatalogType:
 * OFFICE, GROCERY o SCHOOL_SUPPLIES (el del JSON). Cambiar de catálogo = cambiar el valor del enum.
 * Es inmutable: los ítems iniciales se guardan en una lista que no se puede modificar.
 */
@Component
public class Invoice {

    private final Customer customer;
    private final String description;
    private final List<Item> items;

    public Invoice(Customer customer,
                   @Value("${invoice.description}") String description,
                   @ItemCatalog(ItemCatalogType.SCHOOL_SUPPLIES) List<Item> items) {
        this.customer = customer;
        this.description = description;
        this.items = List.copyOf(items);
    }

    public Customer getCustomer() { return customer; }
    public String getDescription() { return description; }
    public List<Item> getItems() { return items; }
}

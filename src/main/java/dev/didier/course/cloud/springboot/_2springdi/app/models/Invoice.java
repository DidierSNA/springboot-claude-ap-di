package dev.didier.course.cloud.springboot._2springdi.app.models;

import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Componente de Spring que depende de Customer y de la lista de supermercado definida en AppConfig
 * (@Qualifier elige entre los dos beans List<Item>: techItems y groceryItems).
 * Spring ve los parámetros del constructor y le pasa los beans que ya tiene creados
 * (inyección de dependencias por constructor; no hace falta @Autowired).
 * Es inmutable: los ítems iniciales se guardan en una lista que no se puede modificar.
 */
@Component
public class Invoice {

    private final Customer customer;
    private final String description;
    private final List<Item> items;

    public Invoice(Customer customer,
                   @Value("${invoice.description}") String description,
                   @Qualifier("groceryItems") List<Item> items) {
        this.customer = customer;
        this.description = description;
        this.items = List.copyOf(items);
    }

    public Customer getCustomer() { return customer; }
    public String getDescription() { return description; }
    public List<Item> getItems() { return items; }
}

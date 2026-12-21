package dev.didier.course.cloud.springboot._2springdi.app.models;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Componente de Spring que depende de Customer.
 * Spring ve el parámetro Customer del constructor y le pasa el bean que ya tiene creado
 * (inyección de dependencias por constructor; no hace falta @Autowired).
 */
@Component
public class Invoice {

    private final Customer customer;
    private final String description;

    public Invoice(Customer customer, @Value("${invoice.description}") String description) {
        this.customer = customer;
        this.description = description;
    }

    public Customer getCustomer() { return customer; }
    public String getDescription() { return description; }
}

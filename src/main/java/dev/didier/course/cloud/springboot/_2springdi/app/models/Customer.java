package dev.didier.course.cloud.springboot._2springdi.app.models;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Componente de Spring: el contenedor crea UNA instancia (singleton por defecto)
 * y la inyecta donde se necesite.
 */
@Component
public class Customer {

    private final String name;
    private final String lastname;

    public Customer(@Value("${customer.name}") String name,
                    @Value("${customer.lastname}") String lastname) {
        this.name = name;
        this.lastname = lastname;
    }

    public String getName() { return name; }
    public String getLastname() { return lastname; }
}

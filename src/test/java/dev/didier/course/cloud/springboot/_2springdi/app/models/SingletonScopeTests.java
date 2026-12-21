package dev.didier.course.cloud.springboot._2springdi.app.models;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

/** Demuestra que Customer e Invoice son singletons: siempre la misma instancia. */
@SpringBootTest
class SingletonScopeTests {

    @Autowired
    private ApplicationContext context;

    @Test
    void customerIsTheSameInstanceEverywhere() {
        Customer first = context.getBean(Customer.class);
        Customer second = context.getBean(Customer.class);
        Invoice invoice = context.getBean(Invoice.class);

        assertThat(first).isSameAs(second);
        assertThat(invoice.getCustomer()).isSameAs(first);
    }
}

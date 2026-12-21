package dev.didier.course.cloud.springboot._2springdi.app.models;

import static org.assertj.core.api.Assertions.assertThat;

import dev.didier.course.cloud.springboot._2springdi.app.dto.InvoiceDto;
import dev.didier.course.cloud.springboot._2springdi.app.services.InvoiceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

@SpringBootTest
class SingletonScopeTests {

    @Autowired
    private ApplicationContext context;

    @Test
    void beansAreSingletons() {
        Customer customer = context.getBean(Customer.class);
        Invoice invoice = context.getBean(Invoice.class);

        assertThat(context.getBean(Customer.class)).isSameAs(customer);
        assertThat(invoice.getCustomer()).isSameAs(customer);
        assertThat(context.getBean(InvoiceService.class)).isSameAs(context.getBean(InvoiceService.class));
    }

    @Test
    void serviceIsSingletonButEachCallGetsItsOwnImmutableCopy() {
        InvoiceService service = context.getBean(InvoiceService.class);

        InvoiceDto first = service.getInvoice();
        InvoiceDto second = service.getInvoice();

        assertThat(first).isEqualTo(second);   // mismos datos
        assertThat(first).isNotSameAs(second); // pero objetos distintos
    }
}

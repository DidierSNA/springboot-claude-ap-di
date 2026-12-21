package dev.didier.course.cloud.springboot._2springdi.app.services;

import static org.assertj.core.api.Assertions.assertThat;

import dev.didier.course.cloud.springboot._2springdi.app.dto.ItemDto;
import dev.didier.course.cloud.springboot._2springdi.app.models.Invoice;
import dev.didier.course.cloud.springboot._2springdi.app.models.Item;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class InvoiceServiceTests {

    @Autowired
    private InvoiceService service;

    @Autowired
    private Invoice invoice;

    @Test
    void schoolSuppliesFromJsonAreInjectedIntoTheInvoice() {
        List<Item> items = invoice.getItems();
        assertThat(items).hasSize(10);
        assertThat(items).extracting(Item::getId).containsExactly(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L);
        assertThat(items).extracting(Item::getName).contains("Cuaderno universitario 100 hojas", "Mochila escolar");
        assertThat(items).allSatisfy(item -> assertThat(item.getCreatedAt()).isNotNull());
    }

    @Test
    void updateKeepsCreatedAtAndSetsUpdatedAt() {
        Item original = Item.create(99L, "Lápiz", new BigDecimal("1.50"), 10);
        Item updated = original.update("Lápiz HB", new BigDecimal("1.80"), 12);

        assertThat(updated).isNotSameAs(original);           // copia nueva: el original no cambia
        assertThat(original.getName()).isEqualTo("Lápiz");
        assertThat(updated.getCreatedAt()).isEqualTo(original.getCreatedAt());
        assertThat(original.getUpdatedAt()).isNull();
        assertThat(updated.getUpdatedAt()).isNotNull();
        assertThat(updated.getTotal()).isEqualByComparingTo("21.60");
    }

    @Test
    void concurrentRequestsGetUniqueIdsAndNoItemIsLost() throws InterruptedException {
        int before = service.getInvoice().items().size();
        Set<Long> ids = ConcurrentHashMap.newKeySet();

        try (ExecutorService pool = Executors.newFixedThreadPool(16)) {
            for (int i = 0; i < 200; i++) {
                int n = i;
                pool.submit(() -> ids.add(service.addItem(
                        new ItemDto(null, "Ítem " + n, BigDecimal.ONE, 1)).id()));
            }
            pool.shutdown();
            assertThat(pool.awaitTermination(10, TimeUnit.SECONDS)).isTrue();
        }

        assertThat(ids).hasSize(200);                               // ningún id repetido
        assertThat(service.getInvoice().items()).hasSize(before + 200); // ningún ítem perdido
        ids.forEach(service::deleteItem);
    }
}

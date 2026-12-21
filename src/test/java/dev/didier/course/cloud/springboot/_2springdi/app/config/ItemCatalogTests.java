package dev.didier.course.cloud.springboot._2springdi.app.config;

import static org.assertj.core.api.Assertions.assertThat;

import dev.didier.course.cloud.springboot._2springdi.app.config.qualifiers.ItemCatalog;
import dev.didier.course.cloud.springboot._2springdi.app.config.qualifiers.ItemCatalogType;
import dev.didier.course.cloud.springboot._2springdi.app.models.Item;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Cada valor del enum resuelve su propio catálogo. */
@SpringBootTest
class ItemCatalogTests {

    @Autowired
    @ItemCatalog(ItemCatalogType.OFFICE)
    private List<Item> office;

    @Autowired
    @ItemCatalog(ItemCatalogType.GROCERY)
    private List<Item> grocery;

    @Autowired
    @ItemCatalog(ItemCatalogType.SCHOOL_SUPPLIES)
    private List<Item> schoolSupplies;

    @Test
    void eachEnumValueSelectsItsCatalog() {
        assertThat(office).hasSize(3).extracting(Item::getName).contains("Teclado mecánico");
        assertThat(grocery).hasSize(8).extracting(Item::getName).contains("Leche entera 1 L");
        assertThat(schoolSupplies).hasSize(10).extracting(Item::getName).contains("Mochila escolar");
    }
}

package dev.didier.course.cloud.springboot._2springdi.app.config.qualifiers;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.beans.factory.annotation.Qualifier;

/**
 * Calificador propio para elegir un catálogo de ítems.
 *
 * Se pone en los dos extremos:
 *  - en el @Bean que produce la lista:    @ItemCatalog(ItemCatalogType.GROCERY)
 *  - en el punto de inyección que la usa: @ItemCatalog(ItemCatalogType.GROCERY) List<Item> items
 *
 * Al estar meta-anotada con @Qualifier, Spring la trata como calificador y compara también el
 * valor del enum. A diferencia de @Qualifier("texto"), un valor mal escrito no compila.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Qualifier
public @interface ItemCatalog {
    ItemCatalogType value();
}

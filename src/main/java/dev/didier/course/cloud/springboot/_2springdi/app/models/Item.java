package dev.didier.course.cloud.springboot._2springdi.app.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Ítem de factura INMUTABLE: todos sus campos son final.
 * Actualizar no modifica el objeto, sino que crea una copia nueva con updatedAt = ahora.
 * Así, un hilo que esté leyendo un ítem nunca lo ve a medio cambiar.
 */
public class Item {

    private final Long id;
    private final String name;
    private final BigDecimal price;
    private final int quantity;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public Item(Long id, String name, BigDecimal price, int quantity,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Ítem nuevo: fija la hora de creación; todavía no tiene actualización. */
    public static Item create(Long id, String name, BigDecimal price, int quantity) {
        return new Item(id, name, price, quantity, LocalDateTime.now(), null);
    }

    /** Devuelve una copia con los datos nuevos; conserva id y createdAt. */
    public Item update(String name, BigDecimal price, int quantity) {
        return new Item(id, name, price, quantity, createdAt, LocalDateTime.now());
    }

    /** Importe de la línea: precio x cantidad. */
    public BigDecimal getTotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}

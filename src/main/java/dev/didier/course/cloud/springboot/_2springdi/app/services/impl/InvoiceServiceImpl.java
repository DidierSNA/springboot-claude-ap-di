package dev.didier.course.cloud.springboot._2springdi.app.services.impl;

import dev.didier.course.cloud.springboot._2springdi.app.dto.InvoiceDto;
import dev.didier.course.cloud.springboot._2springdi.app.dto.ItemDto;
import dev.didier.course.cloud.springboot._2springdi.app.exceptions.ResourceNotFoundException;
import dev.didier.course.cloud.springboot._2springdi.app.mappers.InvoiceMapper;
import dev.didier.course.cloud.springboot._2springdi.app.models.Invoice;
import dev.didier.course.cloud.springboot._2springdi.app.models.Item;
import dev.didier.course.cloud.springboot._2springdi.app.services.InvoiceService;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

/**
 * Singleton compartido por todas las peticiones.
 *
 * Crear y actualizar ítems obliga a tener estado compartido; para que sea seguro con muchos hilos:
 *  - el único estado es un ConcurrentHashMap (lecturas/escrituras seguras entre hilos),
 *  - los ids salen de un AtomicLong (dos peticiones nunca reciben el mismo id),
 *  - los Item son inmutables y se reemplazan de forma atómica con computeIfPresent,
 *  - hacia fuera solo salen DTO nuevos, nunca los objetos internos.
 * Cuando se añada persistencia (JPA/PostgreSQL), este mapa lo reemplaza un repositorio.
 */
@Service
public class InvoiceServiceImpl implements InvoiceService {

    private final Invoice invoice;
    private final InvoiceMapper mapper;
    private final ConcurrentMap<Long, Item> items = new ConcurrentHashMap<>();
    private final AtomicLong sequence;

    public InvoiceServiceImpl(Invoice invoice, InvoiceMapper mapper) {
        this.invoice = invoice;
        this.mapper = mapper;
        invoice.getItems().forEach(item -> items.put(item.getId(), item));
        this.sequence = new AtomicLong(items.keySet().stream().mapToLong(Long::longValue).max().orElse(0));
    }

    @Override
    public InvoiceDto getInvoice() {
        return mapper.toDto(invoice, items.values());
    }

    @Override
    public ItemDto findItem(Long id) {
        return mapper.toDto(getOrThrow(id));
    }

    @Override
    public ItemDto addItem(ItemDto dto) {
        Item item = mapper.toEntity(sequence.incrementAndGet(), dto);
        items.put(item.getId(), item);
        return mapper.toDto(item);
    }

    @Override
    public ItemDto updateItem(Long id, ItemDto dto) {
        Item updated = items.computeIfPresent(id, (key, current) -> mapper.updateEntity(current, dto));
        if (updated == null) {
            throw new ResourceNotFoundException("Item", id);
        }
        return mapper.toDto(updated);
    }

    @Override
    public void deleteItem(Long id) {
        if (items.remove(id) == null) {
            throw new ResourceNotFoundException("Item", id);
        }
    }

    private Item getOrThrow(Long id) {
        Item item = items.get(id);
        if (item == null) {
            throw new ResourceNotFoundException("Item", id);
        }
        return item;
    }
}

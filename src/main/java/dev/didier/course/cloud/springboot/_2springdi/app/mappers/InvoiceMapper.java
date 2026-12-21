package dev.didier.course.cloud.springboot._2springdi.app.mappers;

import dev.didier.course.cloud.springboot._2springdi.app.dto.CustomerDto;
import dev.didier.course.cloud.springboot._2springdi.app.dto.InvoiceDto;
import dev.didier.course.cloud.springboot._2springdi.app.dto.ItemDto;
import dev.didier.course.cloud.springboot._2springdi.app.models.Customer;
import dev.didier.course.cloud.springboot._2springdi.app.models.Invoice;
import dev.didier.course.cloud.springboot._2springdi.app.models.Item;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

/** Conversión explícita entre los modelos y los DTO inmutables. */
@Component
public class InvoiceMapper {

    /** Factura con los ítems actuales (los gestiona el service, no el bean Invoice). */
    public InvoiceDto toDto(Invoice invoice, Collection<Item> items) {
        if (invoice == null) return null;
        List<ItemDto> itemDtos = items.stream()
                .sorted(Comparator.comparing(Item::getId))
                .map(this::toDto)
                .toList();
        BigDecimal total = items.stream().map(Item::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new InvoiceDto(invoice.getDescription(), toDto(invoice.getCustomer()), itemDtos, total);
    }

    public CustomerDto toDto(Customer customer) {
        if (customer == null) return null;
        return new CustomerDto(customer.getName(), customer.getLastname());
    }

    public ItemDto toDto(Item item) {
        if (item == null) return null;
        return new ItemDto(item.getId(), item.getName(), item.getPrice(), item.getQuantity());
    }

    public Customer toEntity(CustomerDto dto) {
        if (dto == null) return null;
        return new Customer(dto.name(), dto.lastname());
    }

    /** Ítem nuevo con el id que asigna el service; createdAt = ahora. */
    public Item toEntity(Long id, ItemDto dto) {
        if (dto == null) return null;
        return Item.create(id, dto.name(), dto.price(), dto.quantity());
    }

    /** Como Item es inmutable, "actualizar" devuelve una copia nueva con updatedAt = ahora. */
    public Item updateEntity(Item item, ItemDto dto) {
        return item.update(dto.name(), dto.price(), dto.quantity());
    }
}

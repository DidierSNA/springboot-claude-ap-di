package dev.didier.course.cloud.springboot._2springdi.app.dto;

import java.math.BigDecimal;
import java.util.List;

/** Copia inmutable de la factura: cada llamada al service devuelve una nueva. */
public record InvoiceDto(String description, CustomerDto customer, List<ItemDto> items, BigDecimal total) {
}

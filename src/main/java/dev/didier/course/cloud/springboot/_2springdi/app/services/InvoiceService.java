package dev.didier.course.cloud.springboot._2springdi.app.services;

import dev.didier.course.cloud.springboot._2springdi.app.dto.InvoiceDto;
import dev.didier.course.cloud.springboot._2springdi.app.dto.ItemDto;

/** Contrato del que depende el controller: no conoce los beans Invoice, Customer ni Item. */
public interface InvoiceService {
    InvoiceDto getInvoice();
    ItemDto findItem(Long id);
    ItemDto addItem(ItemDto dto);
    ItemDto updateItem(Long id, ItemDto dto);
    void deleteItem(Long id);
}

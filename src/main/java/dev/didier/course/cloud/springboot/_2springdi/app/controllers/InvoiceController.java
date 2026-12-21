package dev.didier.course.cloud.springboot._2springdi.app.controllers;

import dev.didier.course.cloud.springboot._2springdi.app.dto.InvoiceDto;
import dev.didier.course.cloud.springboot._2springdi.app.dto.ItemDto;
import dev.didier.course.cloud.springboot._2springdi.app.services.InvoiceService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService service;

    public InvoiceController(InvoiceService service) {
        this.service = service;
    }

    @GetMapping
    public InvoiceDto show() {
        return service.getInvoice();
    }

    @GetMapping("/items/{id}")
    public ItemDto findItem(@PathVariable Long id) {
        return service.findItem(id);
    }

    @PostMapping("/items")
    public ResponseEntity<ItemDto> addItem(@Valid @RequestBody ItemDto dto) {
        ItemDto created = service.addItem(dto);
        return ResponseEntity.created(URI.create("/api/invoices/items/" + created.id())).body(created);
    }

    @PutMapping("/items/{id}")
    public ItemDto updateItem(@PathVariable Long id, @Valid @RequestBody ItemDto dto) {
        return service.updateItem(id, dto);
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        service.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}

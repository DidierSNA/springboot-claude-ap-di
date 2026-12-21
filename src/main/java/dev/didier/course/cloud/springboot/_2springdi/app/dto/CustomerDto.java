package dev.didier.course.cloud.springboot._2springdi.app.dto;

/** Copia inmutable de los datos del cliente que se envía al exterior. */
public record CustomerDto(String name, String lastname) {
}

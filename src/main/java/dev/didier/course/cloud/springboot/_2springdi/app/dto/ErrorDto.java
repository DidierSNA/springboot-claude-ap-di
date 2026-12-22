package dev.didier.course.cloud.springboot._2springdi.app.dto;

import java.time.LocalDateTime;

/**
 * Respuesta de error con los mismos atributos que ProblemDetail (type, title, status, detail,
 * instance) más la fecha y hora en que ocurrió el error. Inmutable.
 */
public record ErrorDto(
        String type,
        String title,
        int status,
        String detail,
        String instance,
        LocalDateTime date) {
}

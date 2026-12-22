package dev.didier.course.cloud.springboot._2springdi.app.controllers;

import dev.didier.course.cloud.springboot._2springdi.app.dto.ErrorDto;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Controlador de excepciones: captura las excepciones que lanzan los controllers y las convierte en
 * una respuesta JSON simple (ErrorDto con fecha), en vez de la respuesta de error por defecto de
 * Spring Boot (con traza).
 */
@RestControllerAdvice
public class AdviceController {

    private static final Logger log = LoggerFactory.getLogger(AdviceController.class);

    /** División por cero (por ejemplo, /api/fail?dividend=10&divisor=0): 500. */
    @ExceptionHandler(ArithmeticException.class)
    public ResponseEntity<ErrorDto> handleArithmetic(ArithmeticException ex, HttpServletRequest request) {
        log.error("Error aritmético capturado: {}", ex.getMessage()); // la causa queda en el log, no en la respuesta
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error aritmético",
                "No se puede dividir entre cero", request);
    }

    /**
     * Parámetro con un tipo que no corresponde (por ejemplo, divisor=2x o divisor=abc cuando se
     * espera un int): Spring no puede convertir el texto y lanza MethodArgumentTypeMismatchException
     * antes de llamar al controller. Es un error del cliente, así que responde 400.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorDto> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                       HttpServletRequest request) {
        String expected = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "otro tipo";
        String detail = "El parámetro '%s' debe ser de tipo %s, pero se recibió '%s'"
                .formatted(ex.getName(), expected, ex.getValue());
        log.warn("Tipo de dato inválido: {}", detail);
        return error(HttpStatus.BAD_REQUEST, "Tipo de dato inválido", detail, request);
    }

    /** Construye el ErrorDto; ResponseEntity fija el estado HTTP, porque un record no lo lleva por sí mismo. */
    private ResponseEntity<ErrorDto> error(HttpStatus status, String title, String detail,
                                           HttpServletRequest request) {
        ErrorDto body = new ErrorDto(
                "about:blank",
                title,
                status.value(),
                detail,
                request.getRequestURI(),
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        return ResponseEntity.status(status).body(body);
    }
}

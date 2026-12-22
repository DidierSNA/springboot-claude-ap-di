package dev.didier.course.cloud.springboot._2springdi.app.controllers;

import dev.didier.course.cloud.springboot._2springdi.app.dto.MessageDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Controlador simple con un GET que devuelve un texto dentro de un objeto JSON. */
@RestController
@RequestMapping("/api/fail")
public class ApiFailController {

    /** JSON con un texto: {"message": "Respuesta desde ApiFailController"}. */
    @GetMapping
    public MessageDto message() {
        return new MessageDto("Respuesta desde ApiFailController");
    }
}

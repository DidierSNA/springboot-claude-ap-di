package dev.didier.course.cloud.springboot._2springdi.app.controllers;

import dev.didier.course.cloud.springboot._2springdi.app.dto.CitiesDto;
import dev.didier.course.cloud.springboot._2springdi.app.dto.MessageDto;
import dev.didier.course.cloud.springboot._2springdi.app.dto.WeatherDto;
import dev.didier.course.cloud.springboot._2springdi.app.services.WeatherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tres GET que responden SIEMPRE con un objeto JSON: uno con un texto, otro con una lista y otro con
 * un objeto. Envolver el texto y la lista en un record da una forma uniforme y permite añadir campos
 * (como responseTimeMs) sin romper a los clientes.
 */
@RestController
@RequestMapping("/api/res")
public class ResController {

    private final WeatherService service;

    public ResController(WeatherService service) {
        this.service = service;
    }

    /** JSON con un texto: {"message": "Hola mundo"}. */
    @GetMapping("/text")
    public MessageDto text() {
        return service.greeting();
    }

    /** JSON con una lista: {"cities": [...]}. */
    @GetMapping("/list")
    public CitiesDto list() {
        return service.cities();
    }

    /** JSON con un objeto: el tiempo y la temperatura de una ciudad (Bogotá por defecto). */
    @GetMapping("/weather")
    public WeatherDto weather(@RequestParam(defaultValue = "Bogotá") String city) {
        return service.weather(city);
    }
}

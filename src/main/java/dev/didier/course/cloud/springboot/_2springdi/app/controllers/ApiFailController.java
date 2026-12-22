package dev.didier.course.cloud.springboot._2springdi.app.controllers;

import dev.didier.course.cloud.springboot._2springdi.app.dto.DivisionDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Controlador con un GET que divide dos números recibidos por parámetro. */
@RestController
@RequestMapping("/api/fail")
public class ApiFailController {

    /**
     * GET /api/fail?dividend=10&divisor=2 divide los dos números (división entera).
     * Con divisor=0 lanza ArithmeticException, que este método NO captura: la captura
     * AdviceController y responde 500 con ErrorDto.
     */
    @GetMapping
    public DivisionDto get(@RequestParam int dividend, @RequestParam int divisor) {
        int result = dividend / divisor; // divisor = 0 -> ArithmeticException: / by zero
        return new DivisionDto(dividend, divisor, result);
    }
}

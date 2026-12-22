package dev.didier.course.cloud.springboot._2springdi.app.dto;

import java.util.List;

/** Una lista envuelta en un objeto JSON: {"cities": [...]}. */
public record CitiesDto(List<String> cities) {

    public CitiesDto {
        cities = List.copyOf(cities); // inmutable aunque llegue una lista modificable
    }
}

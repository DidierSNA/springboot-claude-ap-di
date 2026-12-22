package dev.didier.course.cloud.springboot._2springdi.app.dto;

import java.time.LocalDateTime;

/** Tiempo y temperatura de una ciudad en un momento dado. Solo de salida, inmutable. */
public record WeatherDto(
        String city,
        String condition,
        double temperatureCelsius,
        int humidityPercent,
        LocalDateTime localTime) {
}

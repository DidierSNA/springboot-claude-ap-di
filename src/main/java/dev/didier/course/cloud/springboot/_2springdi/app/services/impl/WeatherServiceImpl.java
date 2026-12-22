package dev.didier.course.cloud.springboot._2springdi.app.services.impl;

import dev.didier.course.cloud.springboot._2springdi.app.dto.CitiesDto;
import dev.didier.course.cloud.springboot._2springdi.app.dto.MessageDto;
import dev.didier.course.cloud.springboot._2springdi.app.dto.WeatherDto;
import dev.didier.course.cloud.springboot._2springdi.app.exceptions.ResourceNotFoundException;
import dev.didier.course.cloud.springboot._2springdi.app.services.WeatherService;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Datos de ejemplo en memoria. El bean es singleton y sin estado mutable: la lista de ciudades es
 * inmutable (List.of) y cada llamada devuelve un DTO nuevo.
 */
@Service
public class WeatherServiceImpl implements WeatherService {

    /** Datos internos de cada ciudad; no salen de la capa de servicio. */
    private record CityWeather(String city, ZoneId zone, String condition,
                               double temperatureCelsius, int humidityPercent) {
    }

    private static final List<CityWeather> CITIES = List.of(
            new CityWeather("Bogotá", ZoneId.of("America/Bogota"), "Nublado", 14.5, 78),
            new CityWeather("Medellín", ZoneId.of("America/Bogota"), "Soleado", 24.0, 60),
            new CityWeather("Ciudad de México", ZoneId.of("America/Mexico_City"), "Parcialmente nublado", 18.2, 45),
            new CityWeather("Madrid", ZoneId.of("Europe/Madrid"), "Lluvia ligera", 9.3, 85),
            new CityWeather("Buenos Aires", ZoneId.of("America/Argentina/Buenos_Aires"), "Despejado", 27.8, 55));

    @Override
    public MessageDto greeting() {
        return new MessageDto("Hola mundo");
    }

    @Override
    public CitiesDto cities() {
        return new CitiesDto(CITIES.stream().map(CityWeather::city).toList());
    }

    @Override
    public WeatherDto weather(String city) {
        CityWeather data = CITIES.stream()
                .filter(c -> c.city().equalsIgnoreCase(city.strip()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("City", city));
        return new WeatherDto(
                data.city(),
                data.condition(),
                data.temperatureCelsius(),
                data.humidityPercent(),
                LocalDateTime.now(data.zone()).truncatedTo(ChronoUnit.SECONDS)); // hora local de la ciudad
    }
}

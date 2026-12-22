package dev.didier.course.cloud.springboot._2springdi.app.services;

import dev.didier.course.cloud.springboot._2springdi.app.dto.CitiesDto;
import dev.didier.course.cloud.springboot._2springdi.app.dto.MessageDto;
import dev.didier.course.cloud.springboot._2springdi.app.dto.WeatherDto;

/** Contrato del que depende ResController. */
public interface WeatherService {

    MessageDto greeting();

    CitiesDto cities();

    WeatherDto weather(String city);
}

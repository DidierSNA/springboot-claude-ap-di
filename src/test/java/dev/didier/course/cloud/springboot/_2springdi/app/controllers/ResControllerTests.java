package dev.didier.course.cloud.springboot._2springdi.app.controllers;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ResControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void textReturnsJsonWithMessageAndIsExcludedFromTheInterceptor() throws Exception {
        mockMvc.perform(get("/api/res/text"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.message").value("Hola mundo"))
                // Excluida del interceptor en WebConfig: no se mide, así que no lleva responseTimeMs.
                .andExpect(jsonPath("$.responseTimeMs").doesNotExist());
    }

    @Test
    void listReturnsJsonWithList() throws Exception {
        mockMvc.perform(get("/api/res/list"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.cities.length()").value(5))
                .andExpect(jsonPath("$.cities[0]").value("Bogotá"))
                .andExpect(jsonPath("$.responseTimeMs").isNumber());
    }

    @Test
    void weatherReturnsJsonObject() throws Exception {
        mockMvc.perform(get("/api/res/weather"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Bogotá"))
                .andExpect(jsonPath("$.condition").value("Nublado"))
                .andExpect(jsonPath("$.temperatureCelsius").value(14.5))
                .andExpect(jsonPath("$.humidityPercent").value(78))
                .andExpect(jsonPath("$.localTime").isString())
                .andExpect(jsonPath("$.responseTimeMs").isNumber());

        mockMvc.perform(get("/api/res/weather").param("city", "madrid"))
                .andExpect(jsonPath("$.city").value("Madrid"));

        mockMvc.perform(get("/api/res/weather").param("city", "Lima"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail", startsWith("City with id Lima")));
    }
}

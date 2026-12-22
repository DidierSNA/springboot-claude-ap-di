package dev.didier.course.cloud.springboot._2springdi.app.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class ApiFailControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void dividesTheParameters() throws Exception {
        mockMvc.perform(get("/api/fail").param("dividend", "10").param("divisor", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dividend").value(10))
                .andExpect(jsonPath("$.divisor").value(3))
                .andExpect(jsonPath("$.result").value(3))
                .andExpect(jsonPath("$.responseTimeMs").isNumber());
    }

    @Test
    void missingParameterIsABadRequest() throws Exception {
        mockMvc.perform(get("/api/fail").param("dividend", "10"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void wrongTypeIsCaughtByAdviceController() throws Exception {
        for (String value : new String[] {"2x", "abc"}) {
            mockMvc.perform(get("/api/fail").param("dividend", "10").param("divisor", value))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Tipo de dato inválido"))
                    .andExpect(jsonPath("$.detail")
                            .value("El parámetro 'divisor' debe ser de tipo int, pero se recibió '" + value + "'"))
                    .andExpect(jsonPath("$.instance").value("/api/fail"))
                    .andExpect(jsonPath("$.date").isString())
                    .andExpect(jsonPath("$.trace").doesNotExist());
        }
    }

    @Test
    void divisionByZeroIsCaughtByAdviceController(CapturedOutput output) throws Exception {
        // El controller no captura la ArithmeticException; la captura AdviceController.
        mockMvc.perform(get("/api/fail").param("dividend", "10").param("divisor", "0"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.title").value("Error aritmético"))
                .andExpect(jsonPath("$.detail").value("No se puede dividir entre cero"))
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.instance").value("/api/fail"))
                .andExpect(jsonPath("$.date").isString())
                .andExpect(jsonPath("$.trace").doesNotExist())
                .andExpect(jsonPath("$.responseTimeMs").isNumber());

        assertThat(output.getOut())
                .contains("Error aritmético capturado: / by zero")
                .containsPattern("GET /api/fail -> 500 en \\d+ ms \\[ApiFailController#get\\]");
    }
}

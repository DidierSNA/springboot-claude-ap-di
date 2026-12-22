package dev.didier.course.cloud.springboot._2springdi.app.interceptors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class ResponseTimeInterceptorTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Test
    void logsResponseTimeOfApiEndpoints(CapturedOutput output) throws Exception {
        mockMvc.perform(get("/api/invoices")).andExpect(status().isOk());
        mockMvc.perform(get("/api/invoices/items/999")).andExpect(status().isNotFound());

        assertThat(output.getOut())
                .containsPattern("GET /api/invoices -> 200 en \\d+ ms \\[InvoiceController#show")
                .containsPattern("GET /api/invoices/items/999 -> 404 en \\d+ ms");
    }

    @Test
    void responseTimeIsAddedToTheJsonBody() throws Exception {
        mockMvc.perform(get("/api/invoices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Compras de útiles escolares"))
                .andExpect(jsonPath("$.items.length()").value(10))
                .andExpect(jsonPath("$.responseTimeMs").isNumber());

        mockMvc.perform(get("/api/invoices/items/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.responseTimeMs").isNumber());

        // Errores (ProblemDetail): 404 y 400 también llevan el tiempo.
        mockMvc.perform(get("/api/invoices/items/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.responseTimeMs").isNumber());

        mockMvc.perform(post("/api/invoices/items").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.responseTimeMs").isNumber());
    }

    @Test
    void jsonAndLogShowExactlyTheSameTime(CapturedOutput output) throws Exception {
        for (String uri : new String[] {"/api/invoices", "/api/invoices/items/2", "/api/invoices/items/999"}) {
            var result = mockMvc.perform(get(uri)).andReturn();
            var json = jsonMapper.readTree(result.getResponse().getContentAsString());
            long fromJson = json.get("responseTimeMs").asLong();
            int status = result.getResponse().getStatus();

            assertThat(output.getOut()).contains("GET " + uri + " -> " + status + " en " + fromJson + " ms");
        }
    }

    @Test
    void slowRequestsAreLoggedAsWarning(CapturedOutput output) throws Exception {
        // Umbral negativo: cualquier petición cuenta como lenta.
        var interceptor = new ResponseTimeInterceptor(-1);
        var request = new MockHttpServletRequest("GET", "/api/invoices");
        var response = new MockHttpServletResponse();

        interceptor.preHandle(request, response, new Object());
        interceptor.afterCompletion(request, response, new Object(), null);

        assertThat(output.getOut()).containsPattern("WARN .*Petición lenta: GET /api/invoices -> 200 en \\d+ ms \\(umbral -1 ms\\)");
    }
}

package dev.didier.course.cloud.springboot._2springdi.app.interceptors;

import dev.didier.course.cloud.springboot._2springdi.app.Application;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * Añade {@code "responseTimeMs"} al JSON de cada respuesta de la API.
 *
 * <p>Trabaja junto a {@link ResponseTimeInterceptor}: el interceptor guarda el inicio en
 * {@code preHandle}; este advice fija la duración justo antes de escribir el cuerpo, y el
 * interceptor registra en el log ese mismo valor. Hace falta un advice
 * porque en {@code postHandle}/{@code afterCompletion} el JSON ya se envió y no se puede cambiar.
 *
 * <p>Solo se aplica a los controllers y handlers de errores de este proyecto (no a springdoc ni a
 * actuator) y solo a cuerpos que son objetos JSON. Los DTOs no cambian: el campo se añade al
 * convertir el DTO a JSON. Una respuesta sin cuerpo (DELETE 204) no lo lleva.
 */
@RestControllerAdvice(basePackageClasses = Application.class)
public class ResponseTimeBodyAdvice implements ResponseBodyAdvice<Object> {

    public static final String FIELD = "responseTimeMs";

    private final JsonMapper jsonMapper;

    public ResponseTimeBodyAdvice(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public boolean supports(MethodParameter returnType,
                            Class<? extends HttpMessageConverter<?>> converterType) {
        return JacksonJsonHttpMessageConverter.class.isAssignableFrom(converterType);
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType contentType,
                                  Class<? extends HttpMessageConverter<?>> converterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        if (body == null || !(request instanceof ServletServerHttpRequest servletRequest)) {
            return body;
        }
        // Mismo valor que luego registra el interceptor en el log: se calcula una vez y se reutiliza.
        Long elapsedMs = ResponseTimeInterceptor.elapsedMs(servletRequest.getServletRequest());
        if (elapsedMs == null) {
            return body;
        }

        // Errores 400/404: ProblemDetail ya admite propiedades extra.
        if (body instanceof ProblemDetail problem) {
            problem.setProperty(FIELD, elapsedMs);
            return problem;
        }
        // DTOs: se convierten a un objeto JSON y se les añade el campo.
        JsonNode json = jsonMapper.valueToTree(body);
        if (!(json instanceof ObjectNode object)) {
            return body; // listas o valores simples: se dejan tal cual
        }
        return object.put(FIELD, elapsedMs);
    }
}

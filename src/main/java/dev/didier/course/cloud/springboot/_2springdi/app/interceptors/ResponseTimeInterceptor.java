package dev.didier.course.cloud.springboot._2springdi.app.interceptors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Mide cuánto tarda cada petición en responder.
 *
 * <p>Es un singleton que atiende todas las peticiones a la vez, así que NO guarda el tiempo de
 * inicio en un campo (lo pisarían otros hilos): lo guarda en un atributo de la propia petición.
 * Si la petición supera el umbral {@code app.response-time.threshold-ms}, se registra como WARN.
 */
@Component
public class ResponseTimeInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(ResponseTimeInterceptor.class);
    static final String START_ATTRIBUTE = ResponseTimeInterceptor.class.getName() + ".start";
    static final String ELAPSED_ATTRIBUTE = ResponseTimeInterceptor.class.getName() + ".elapsedMs";

    private final long thresholdMs;

    public ResponseTimeInterceptor(@Value("${app.response-time.threshold-ms:500}") long thresholdMs) {
        this.thresholdMs = thresholdMs;
    }

    /** Antes del controller: guarda el instante de inicio. */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_ATTRIBUTE, System.nanoTime());
        log.info("Entrando en preHandle");
        return true; // true = deja seguir la petición hacia el controller
    }

    /**
     * Calcula la duración UNA sola vez por petición y la guarda en la petición; las llamadas
     * siguientes devuelven el mismo valor. Así el JSON (ResponseTimeBodyAdvice, que llama primero,
     * justo antes de escribir el cuerpo) y el log (afterCompletion) muestran exactamente el mismo número.
     * Devuelve null si la petición no pasó por preHandle.
     */
    static Long elapsedMs(HttpServletRequest request) {
        if (request.getAttribute(ELAPSED_ATTRIBUTE) instanceof Long elapsed) {
            return elapsed;
        }
        if (!(request.getAttribute(START_ATTRIBUTE) instanceof Long start)) {
            return null;
        }
        long elapsed = (System.nanoTime() - start) / 1_000_000;
        request.setAttribute(ELAPSED_ATTRIBUTE, elapsed);
        return elapsed;
    }

    /**
     * Al terminar (incluso si hubo una excepción): registra la duración. Si la respuesta llevaba JSON,
     * se reutiliza el valor que ya se escribió en él; si no tenía cuerpo (DELETE 204), se calcula aquí.
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        Long elapsedMs = elapsedMs(request);
        if (elapsedMs == null) {
            return;
        }
        String endpoint = handler instanceof HandlerMethod method
                ? method.getBeanType().getSimpleName() + "#" + method.getMethod().getName()
                : "-";

        // Excepción no capturada: aquí el estado aún es 200, porque el 500 lo pone después el contenedor.
        if (ex != null) {
            log.error("{} {} -> 500 en {} ms [{}] por {}: {}",
                    request.getMethod(), request.getRequestURI(), elapsedMs, endpoint,
                    ex.getClass().getSimpleName(), ex.getMessage());
            return;
        }

        if (elapsedMs > thresholdMs) {
            log.warn("Petición lenta: {} {} -> {} en {} ms (umbral {} ms) [{}]",
                    request.getMethod(), request.getRequestURI(), response.getStatus(),
                    elapsedMs, thresholdMs, endpoint);
        } else {
            log.info("{} {} -> {} en {} ms [{}]",
                    request.getMethod(), request.getRequestURI(), response.getStatus(),
                    elapsedMs, endpoint);
        }
    }
}

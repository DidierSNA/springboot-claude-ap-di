package dev.didier.course.cloud.springboot._2springdi.app.config;

import dev.didier.course.cloud.springboot._2springdi.app.interceptors.ResponseTimeInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Registra los interceptores de Spring MVC. El interceptor llega por inyección por constructor. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final ResponseTimeInterceptor responseTimeInterceptor;

    public WebConfig(ResponseTimeInterceptor responseTimeInterceptor) {
        this.responseTimeInterceptor = responseTimeInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Todos los endpoints REST del proyecto (/api/**) menos /api/res/text, que queda excluido.
        // Swagger y actuator quedan fuera porque no están bajo /api.
        registry.addInterceptor(responseTimeInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/res/text");
    }
}

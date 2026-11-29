package pe.edu.ulima.creatiflow.iam.infrastructure.authorization;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Registra el interceptor en toda la API, excepto registrarse e iniciar sesión (rutas públicas). */
@Configuration
public class AuthorizationConfiguration implements WebMvcConfigurer {

    private final BearerTokenAuthorizationInterceptor interceptor;

    public AuthorizationConfiguration(BearerTokenAuthorizationInterceptor interceptor) {
        this.interceptor = interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(interceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/v1/authentication/sign-up", "/api/v1/authentication/sign-in");
    }
}

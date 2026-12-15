package com.biblioteca.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Documentación OpenAPI de la API REST, visible en /swagger-ui.html.
// El esquema "bearerAuth" activa el botón Authorize para pegar el token JWT.
// Solo los endpoints protegidos lo piden (@SecurityRequirement en cada método).
@Configuration
public class OpenApiConfig {

    public static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI bibliotecaOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API REST Biblioteca - Producto 4")
                        .version("1.0")
                        .description("Endpoints públicos de consulta y endpoints protegidos "
                                + "con JWT. Para los protegidos: POST /api/auth/login, copiar "
                                + "el token y pulsar Authorize."))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}

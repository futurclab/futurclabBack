package org.vedruna.futurjob.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de la documentación OpenAPI (Swagger).
 *
 * <p>{@code @OpenAPIDefinition}: define el título, la versión y la descripción de la API y aplica
 * el esquema de seguridad JWT a todos los endpoints. {@code @SecurityScheme}: declara el esquema
 * "bearerAuth" (token JWT en la cabecera Authorization), lo que habilita el botón "Authorize" de
 * Swagger UI para probar los endpoints protegidos.
 */
@Configuration
@OpenAPIDefinition(
    info =
        @Info(
            title = "Futurjob API",
            version = "v1",
            description = "API REST de Futurjob: plataforma de prácticas para estudiantes."),
    security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description =
        "Pega aquí el access_token obtenido en /api/v1/auth/login (sin la palabra Bearer).")
public class OpenApiConfig {}

package com.mycompany.partnerorganizationservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Swagger UI at http://localhost:8093/swagger-ui.html, with an "Authorize" button for the access token. */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Partner Organization Service", version = "v1",
                description = "Partner organizations, projects, assignments, dashboard and audit logs"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}

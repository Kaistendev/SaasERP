package dev.kaisten.SaasErp.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 3 / Swagger configuration for the SaasERP REST API.
 *
 * <p>Exposes the interactive API documentation at
 * <a href="/swagger-ui.html">/swagger-ui.html</a>.
 *
 * <p>Registers a global JWT Bearer security scheme so that every protected endpoint
 * shows an "Authorize" button in the Swagger UI, allowing testers to send tokens
 * without leaving the browser.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Builds the {@link OpenAPI} bean with API metadata and a global JWT security requirement.
     *
     * <p>The security scheme named {@code bearerAuth} is applied globally to all operations,
     * meaning every endpoint requires a valid JWT Bearer token unless explicitly excluded.
     *
     * @return the configured {@link OpenAPI} instance used by SpringDoc to generate the spec.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        // Must match the name declared in @SecurityRequirement annotations on individual controllers
        final String securitySchemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info().title("SaasERP API").version("1.0.0").description("API documentation for the SaasERP system"))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(
                        new Components()
                                .addSecuritySchemes(securitySchemeName,
                                        new SecurityScheme()
                                                .name(securitySchemeName)
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                )
                );
    }
}

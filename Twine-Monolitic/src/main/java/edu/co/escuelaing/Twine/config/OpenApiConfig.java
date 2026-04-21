package edu.co.escuelaing.Twine.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI twineOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Twine API")
                        .description("""
                                REST API for the **Twine** social media platform.

                                ## Authentication
                                Most endpoints require a valid **Auth0 JWT Bearer token**.
                                Public endpoints (stream feed and individual post lookup) are accessible without authentication.

                                ## How to authenticate
                                1. Obtain a JWT token from Auth0.
                                2. Click **Authorize** and enter: `<your_token>` (without the "Bearer" prefix — Swagger adds it automatically).
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Twine Team")
                                .email("willicami123456789@gmail.com")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                                .name(BEARER_AUTH)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Auth0 JWT token. Paste only the token value — the 'Bearer ' prefix is added automatically.")));
    }
}

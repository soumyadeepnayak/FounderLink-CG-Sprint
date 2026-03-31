package com.founderlink.authservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("FounderLink Auth Service API")
                        .description("Handles registration, login, and token refresh. " +
                                "Use /api/auth/login to obtain a Bearer token, then " +
                                "use it in the other services' Swagger UIs via the Authorize button.")
                        .version("1.0.0"));
    }
}

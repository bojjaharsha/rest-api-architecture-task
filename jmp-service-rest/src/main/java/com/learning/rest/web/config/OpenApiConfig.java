package com.learning.rest.web.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI restApiTaskOpenApi() {
        return new OpenAPI().info(new Info()
                .title("JMP User & Subscription REST API")
                .description("REST API Architecture Practical Task — Spring Boot 3, JPA, Converters, OpenAPI & Richardson Maturity Levels 0–3")
                .version("1.0.0"));
    }
}
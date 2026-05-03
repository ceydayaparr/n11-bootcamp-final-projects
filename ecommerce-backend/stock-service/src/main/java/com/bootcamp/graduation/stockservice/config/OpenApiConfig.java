package com.bootcamp.graduation.stockservice.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI stockServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Stock Service API")
                        .description("Stock management. Reserve/release/commit pattern for saga choreography. " +
                                "RabbitMQ listener for order.stock.reserve.requested events.")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Bootcamp Graduation Project")
                                .email("graduation@bootcamp.local"))
                        .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}

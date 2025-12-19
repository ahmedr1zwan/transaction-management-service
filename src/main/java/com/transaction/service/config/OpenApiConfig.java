package com.transaction.service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI transactionManagementOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Transaction Management Service API")
                .description("RESTful API for managing accounts and processing financial transactions with strong consistency guarantees")
                .version("v1.0.0")
                .contact(new Contact()
                    .name("Transaction Management Service")
                    .email("support@example.com"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")));
    }
}


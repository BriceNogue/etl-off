package org.sdv.etl.config;

/**
 * Import
 */

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI etlOffOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("ETL Open Food Facts API")
                        .description("API REST d'accès aux produits alimentaires français issus d'Open Food Facts")
                        .version("1.0")
                        .contact(new Contact().name("SDV - Optimisation BackEnd")));
    }
}

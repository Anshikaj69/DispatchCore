package com.dispatchcore.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Minimal OpenAPI metadata so Swagger UI is reachable from Milestone 1 onward
 * and grows automatically as each module adds its own controllers —
 * no per-module Swagger wiring is ever required.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI dispatchCoreOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("DispatchCore API")
                        .version("v1")
                        .description("Order Fulfillment & Inventory Management Platform — REST API"));
    }
}

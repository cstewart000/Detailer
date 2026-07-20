package com.detailer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
  @Bean
  OpenAPI detailerOpenApi() {
    return new OpenAPI()
        .info(new Info()
            .title("Detailer API")
            .description("Upload DWG/PDF drawings, extract details (excluding title blocks), "
                + "tag, search, and download attributed DXF files. OpenAPI 3 compliant.")
            .version("1.0.0")
            .contact(new Contact().name("Detailer").email("support@detailer.local"))
            .license(new License().name("MIT")));
  }
}

package com.js.smartvolt.asiste_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI asistenteOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AsisteSV API")
                        .description("API REST del microservicio ms-asiste-api para la gestion de faenas, "
                                + "turnos, horas extra, alertas y marcas de asistencia de AsisteSV.")
                        .version("0.0.1-SNAPSHOT"));
    }
}

package com.clinica.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI sigcaoOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("SIGCAO — API REST")
						.description("Backend SIGCAO: autenticación JWT y contratos para módulos clínicos/administrativos.")
						.version("0.1.0"));
	}
}

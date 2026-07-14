package pe.edu.utp.sunat.advisory.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI taxAdvisoryOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Tax Advisory Service API")
                .version("1.0.0")
                .description("Microservicio de alertas y recomendaciones tributarias SIMULADAS para una "
                        + "prueba de concepto academica. Consulta al tax-analysis-service por REST. "
                        + "Las reglas y datos NO son oficiales de SUNAT ni tienen validez tributaria."));
    }
}

package pe.edu.utp.sunat.analysis.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI taxAnalysisOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Tax Analysis Service API")
                .version("1.0.0")
                .description("Microservicio de analisis tributario SIMULADO para una prueba de concepto "
                        + "academica (Arquitectura Empresarial, SOA y Microservicios). "
                        + "Las reglas y datos NO son oficiales de SUNAT ni tienen validez tributaria."));
    }
}

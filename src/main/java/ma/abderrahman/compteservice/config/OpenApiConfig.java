package ma.abderrahman.compteservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI compteServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Compte Service API")
                .description("API REST du micro-service de gestion de comptes")
                .version("1.0"));
    }
}

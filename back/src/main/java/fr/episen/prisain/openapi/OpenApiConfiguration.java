package fr.episen.prisain.openapi;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** En-tête du contrat OpenAPI. Le contrat lui-même est généré depuis les controllers et les DTO (ADR-005). */
@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI apiPrisain() {
        return new OpenAPI().info(new Info()
                .title("API PRI-SAIN")
                .version("R1")
                .description("Supervision de la santé des détenus. Données fictives uniquement."));
    }
}

package it.wellmet.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Metadati della documentazione OpenAPI, consultabile su /swagger-ui.html. */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "WellMet API",
                version = "1.0.0",
                description = """
                        API REST della piattaforma WellMet del Centro Medico Aurora.
                        Per provare gli endpoint protetti: eseguire POST /api/auth/login con un account dimostrativo,
                        copiare il token restituito e incollarlo nel pulsante "Authorize".""",
                contact = @Contact(name = "Centro Medico Aurora")),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}

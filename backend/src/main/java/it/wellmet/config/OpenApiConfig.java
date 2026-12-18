package it.wellmet.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MapSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import java.util.Set;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Metadati della documentazione OpenAPI, consultabile su /swagger-ui.html. */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "WellMet API",
                version = "1.0.0",
                description = """
                        API REST della piattaforma WellMet di un centro medico polispecialistico.
                        Per provare gli endpoint protetti: eseguire POST /api/auth/login con un account dimostrativo,
                        copiare il token restituito e incollarlo nel pulsante "Authorize".
                        Gli errori sono restituiti nel formato Problem Details (RFC 9457).""",
                contact = @Contact(name = "Centro Medico Polispecialistico")),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {

    private static final String PROBLEMA = "Problema";

    /** Operazioni che possono essere rifiutate per un conflitto con lo stato dei dati (HTTP 409). */
    private static final Set<String> CON_CONFLITTO = Set.of(
            "POST /api/auth/registrazione",
            "POST /api/paziente/appuntamenti",
            "POST /api/paziente/appuntamenti/{id}/annulla",
            "POST /api/medico/fasce",
            "DELETE /api/medico/fasce/{id}",
            "POST /api/medico/appuntamenti/{id}/referto");

    /**
     * Documenta su ogni operazione le risposte di errore che l'API può restituire, così chi la integra
     * conosce in anticipo i casi da gestire. Le regole seguono la configurazione di sicurezza, GestoreErrori
     * ed ErroriSicurezza.
     */
    @Bean
    public OpenApiCustomizer risposteDiErrore() {
        return openApi -> {
            openApi.getComponents().addSchemas(PROBLEMA, schemaProblema());
            openApi.getPaths().forEach((percorso, voce) -> voce.readOperationsMap().forEach(
                    (metodo, operazione) -> aggiungiErrori(metodo + " " + percorso, percorso, operazione)));
        };
    }

    private static void aggiungiErrori(String chiave, String percorso, Operation operazione) {
        ApiResponses risposte = operazione.getResponses();
        boolean pubblica = operazione.getSecurity() != null && operazione.getSecurity().isEmpty();
        boolean conDati = operazione.getRequestBody() != null
                || (operazione.getParameters() != null && !operazione.getParameters().isEmpty());

        if (conDati) {
            risposte.addApiResponse("400", problema("Dati non validi: il dettaglio indica cosa correggere"));
        }
        if (!pubblica) {
            risposte.addApiResponse("401", problema("Token JWT mancante, scaduto o non valido"));
        } else if (chiave.equals("POST /api/auth/login")) {
            risposte.addApiResponse("401", problema("Email o password non corretti"));
        }
        if (percorso.startsWith("/api/paziente/") || percorso.startsWith("/api/medico/")) {
            risposte.addApiResponse("403", problema("L'utente non ha il ruolo richiesto"));
        }
        if (percorso.contains("{") || chiave.equals("POST /api/paziente/appuntamenti")) {
            risposte.addApiResponse("404", problema("Risorsa inesistente o non accessibile all'utente"));
        }
        if (CON_CONFLITTO.contains(chiave)) {
            risposte.addApiResponse("409", problema("Operazione non consentita dallo stato attuale dei dati"));
        }
    }

    private static ApiResponse problema(String descrizione) {
        Schema<?> riferimento = new Schema<>().$ref("#/components/schemas/" + PROBLEMA);
        return new ApiResponse().description(descrizione)
                .content(new Content().addMediaType("application/problem+json", new MediaType().schema(riferimento)));
    }

    private static Schema<?> schemaProblema() {
        return new ObjectSchema()
                .description("Errore nel formato Problem Details (RFC 9457) prodotto da GestoreErrori o, per 401 e 403, da ErroriSicurezza")
                .addProperty("type", new StringSchema().example("about:blank"))
                .addProperty("title", new StringSchema().example("Operazione non consentita"))
                .addProperty("status", new IntegerSchema().example(409))
                .addProperty("detail", new StringSchema().example("La fascia oraria selezionata è già stata prenotata"))
                .addProperty("instance", new StringSchema().example("/api/paziente/appuntamenti"))
                .addProperty("errori", new MapSchema().additionalProperties(new StringSchema())
                        .description("Solo per i dati non validi: il messaggio di errore di ogni campo"));
    }
}

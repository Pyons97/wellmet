package it.wellmet.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/**
 * Risposte 401 e 403 nel formato Problem Details (RFC 9457), come tutti gli altri errori dell'API.
 * Questi rifiuti avvengono nei filtri di Spring Security, prima di arrivare ai controller, quindi
 * GestoreErrori non li intercetta. L'intestazione WWW-Authenticate resta quella standard dei token
 * Bearer (RFC 6750), impostata dai gestori predefiniti di Spring.
 */
@Component
public class ErroriSicurezza implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final BearerTokenAuthenticationEntryPoint bearer = new BearerTokenAuthenticationEntryPoint();
    private final BearerTokenAccessDeniedHandler bearerNegato = new BearerTokenAccessDeniedHandler();
    private final ObjectMapper json;

    public ErroriSicurezza(ObjectMapper json) {
        this.json = json;
    }

    /** Token mancante, scaduto o non valido. */
    @Override
    public void commence(HttpServletRequest richiesta, HttpServletResponse risposta, AuthenticationException e)
            throws IOException {
        bearer.commence(richiesta, risposta, e);
        scrivi(richiesta, risposta, HttpStatus.UNAUTHORIZED, "Accesso richiesto",
                "Token mancante, scaduto o non valido: effettua di nuovo l'accesso");
    }

    /** Utente autenticato ma senza il ruolo richiesto, ad esempio un paziente nell'area del medico. */
    @Override
    public void handle(HttpServletRequest richiesta, HttpServletResponse risposta, AccessDeniedException e)
            throws IOException {
        bearerNegato.handle(richiesta, risposta, e);
        scrivi(richiesta, risposta, HttpStatus.FORBIDDEN, "Accesso negato",
                "Non hai i permessi per questa operazione");
    }

    private void scrivi(HttpServletRequest richiesta, HttpServletResponse risposta, HttpStatus stato,
                        String titolo, String dettaglio) throws IOException {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(stato, dettaglio);
        problema.setTitle(titolo);
        problema.setInstance(URI.create(richiesta.getRequestURI()));
        risposta.setStatus(stato.value());
        risposta.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        json.writeValue(risposta.getOutputStream(), problema);
    }
}

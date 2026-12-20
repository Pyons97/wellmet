package it.wellmet.web;

import it.wellmet.exception.WellMetException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Traduce le eccezioni in risposte HTTP uniformi nel formato standard "Problem Details" (RFC 9457),
 * così il frontend riceve sempre un messaggio leggibile da mostrare all'utente.
 */
@RestControllerAdvice
public class GestoreErrori {

    private static final Logger log = LoggerFactory.getLogger(GestoreErrori.class);

    @ExceptionHandler(WellMetException.class)
    public ProblemDetail erroreApplicativo(WellMetException e) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(e.getStato(), e.getMessage());
        problema.setTitle(e.getTitolo());
        return problema;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail datiNonValidi(MethodArgumentNotValidException e) {
        Map<String, String> errori = new LinkedHashMap<>();
        for (FieldError campo : e.getBindingResult().getFieldErrors()) {
            errori.putIfAbsent(campo.getField(), campo.getDefaultMessage());
        }
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                errori.values().stream().findFirst().orElse("Dati non validi"));
        problema.setTitle("Dati non validi");
        problema.setProperty("errori", errori);
        return problema;
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail conflittoConcorrente(ObjectOptimisticLockingFailureException e) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "La fascia oraria è appena stata prenotata da un altro paziente: scegline un'altra");
        problema.setTitle("Operazione non consentita");
        return problema;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ProblemDetail richiestaIllegibile(Exception e) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Richiesta non valida: controlla il formato dei dati inviati");
        problema.setTitle("Dati non validi");
        return problema;
    }

    /** Dati non validi negli elementi di un elenco, ad esempio le soglie inviate tutte insieme. */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail elementiNonValidi(HandlerMethodValidationException e) {
        String messaggio = e.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse("Dati non validi");
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, messaggio);
        problema.setTitle("Dati non validi");
        return problema;
    }

    /**
     * Tutti gli altri errori. Quelli riconosciuti da Spring (indirizzo inesistente, metodo o formato
     * non supportati) mantengono il proprio codice di stato; quelli imprevisti diventano un 500
     * senza dettagli interni, che restano solo nel log del server.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> altriErrori(Exception e) {
        if (e instanceof ErrorResponse errore && errore.getStatusCode().is4xxClientError()) {
            HttpStatusCode stato = errore.getStatusCode();
            ProblemDetail problema = switch (stato.value()) {
                case 404 -> problema(stato, "Risorsa non trovata", "L'indirizzo richiesto non esiste");
                case 405 -> problema(stato, "Metodo non consentito", "Il metodo HTTP usato non è previsto per questo indirizzo");
                case 415 -> problema(stato, "Formato non supportato", "I dati devono essere inviati in formato JSON");
                default -> problema(stato, "Richiesta non valida", "La richiesta non può essere elaborata");
            };
            return ResponseEntity.status(stato).headers(errore.getHeaders()).body(problema);
        }
        log.error("Errore imprevisto durante l'elaborazione della richiesta", e);
        return ResponseEntity.internalServerError().body(problema(HttpStatus.INTERNAL_SERVER_ERROR,
                "Errore del server", "Si è verificato un errore imprevisto: riprova tra qualche istante"));
    }

    private static ProblemDetail problema(HttpStatusCode stato, String titolo, String dettaglio) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(stato, dettaglio);
        problema.setTitle(titolo);
        return problema;
    }
}

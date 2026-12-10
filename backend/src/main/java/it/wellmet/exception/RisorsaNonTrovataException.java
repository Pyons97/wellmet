package it.wellmet.exception;

import org.springframework.http.HttpStatus;

/** La risorsa richiesta non esiste o non è visibile all'utente autenticato. */
public class RisorsaNonTrovataException extends WellMetException {

    public RisorsaNonTrovataException(String messaggio) {
        super(messaggio);
    }

    @Override
    public HttpStatus getStato() {
        return HttpStatus.NOT_FOUND;
    }

    @Override
    public String getTitolo() {
        return "Risorsa non trovata";
    }
}

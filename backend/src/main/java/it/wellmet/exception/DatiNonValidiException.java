package it.wellmet.exception;

import org.springframework.http.HttpStatus;

/** I dati inviati sono formalmente corretti ma non accettabili (es. valore clinico non plausibile). */
public class DatiNonValidiException extends WellMetException {

    public DatiNonValidiException(String messaggio) {
        super(messaggio);
    }

    @Override
    public HttpStatus getStato() {
        return HttpStatus.BAD_REQUEST;
    }

    @Override
    public String getTitolo() {
        return "Dati non validi";
    }
}

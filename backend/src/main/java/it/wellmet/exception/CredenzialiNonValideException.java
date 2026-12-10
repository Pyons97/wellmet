package it.wellmet.exception;

import org.springframework.http.HttpStatus;

/** Email o password errate. Il messaggio è volutamente generico per non rivelare quali account esistono. */
public class CredenzialiNonValideException extends WellMetException {

    public CredenzialiNonValideException() {
        super("Email o password non corretti");
    }

    @Override
    public HttpStatus getStato() {
        return HttpStatus.UNAUTHORIZED;
    }

    @Override
    public String getTitolo() {
        return "Accesso negato";
    }
}

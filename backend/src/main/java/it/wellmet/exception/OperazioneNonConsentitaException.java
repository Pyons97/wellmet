package it.wellmet.exception;

import org.springframework.http.HttpStatus;

/** L'operazione viola una regola di business (es. fascia già prenotata, annullamento tardivo). */
public class OperazioneNonConsentitaException extends WellMetException {

    public OperazioneNonConsentitaException(String messaggio) {
        super(messaggio);
    }

    @Override
    public HttpStatus getStato() {
        return HttpStatus.CONFLICT;
    }

    @Override
    public String getTitolo() {
        return "Operazione non consentita";
    }
}

package it.wellmet.exception;

import org.springframework.http.HttpStatus;

/**
 * Classe base delle eccezioni applicative. Ogni sottoclasse dichiara lo stato HTTP
 * con cui deve essere comunicata al client: il gestore centralizzato degli errori
 * sfrutta il polimorfismo senza dover conoscere i singoli tipi.
 */
public abstract class WellMetException extends RuntimeException {

    protected WellMetException(String messaggio) {
        super(messaggio);
    }

    public abstract HttpStatus getStato();

    public abstract String getTitolo();
}

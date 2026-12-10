package it.wellmet.security;

import org.springframework.security.oauth2.jwt.Jwt;

/** Ricava dal token l'identificativo dell'utente che sta effettuando la richiesta. */
public final class UtenteAutenticato {

    private UtenteAutenticato() {
    }

    public static Long id(Jwt token) {
        return Long.valueOf(token.getSubject());
    }
}

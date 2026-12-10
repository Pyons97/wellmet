package it.wellmet.web.dto;

/** Token JWT da inviare nell'header Authorization e dati dell'utente autenticato. */
public record LoginResponse(String token, UtenteDto utente) {
}

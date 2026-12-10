package it.wellmet.service;

import it.wellmet.domain.Misurazione;

/** Evento pubblicato ogni volta che un paziente registra una nuova misurazione. */
public record MisurazioneRegistrataEvent(Misurazione misurazione) {
}

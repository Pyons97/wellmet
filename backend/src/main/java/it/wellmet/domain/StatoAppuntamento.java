package it.wellmet.domain;

/** Ciclo di vita di un appuntamento: PRENOTATO → COMPLETATO (con referto) oppure ANNULLATO. */
public enum StatoAppuntamento {
    PRENOTATO,
    COMPLETATO,
    ANNULLATO
}

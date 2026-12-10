package it.wellmet.web.dto;

import it.wellmet.domain.Specializzazione;

public record SpecializzazioneDto(Long id, String nome, String descrizione) {

    public static SpecializzazioneDto da(Specializzazione s) {
        return new SpecializzazioneDto(s.getId(), s.getNome(), s.getDescrizione());
    }
}

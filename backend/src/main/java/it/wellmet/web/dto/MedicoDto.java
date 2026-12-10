package it.wellmet.web.dto;

import it.wellmet.domain.Medico;

public record MedicoDto(Long id, String nomeCompleto, Long specializzazioneId, String specializzazione,
                        String presentazione) {

    public static MedicoDto da(Medico m) {
        return new MedicoDto(m.getId(), m.getNomeCompleto(), m.getSpecializzazione().getId(),
                m.getSpecializzazione().getNome(), m.getPresentazione());
    }
}

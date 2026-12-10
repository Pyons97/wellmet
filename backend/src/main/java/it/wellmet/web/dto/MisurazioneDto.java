package it.wellmet.web.dto;

import it.wellmet.domain.Misurazione;
import it.wellmet.domain.TipoParametro;
import java.time.LocalDateTime;

public record MisurazioneDto(Long id, TipoParametro tipo, String etichetta, double valore, String unita,
                             LocalDateTime rilevataIl, String note, boolean fuoriSoglia) {

    public static MisurazioneDto da(Misurazione m) {
        return new MisurazioneDto(m.getId(), m.getTipo(), m.getTipo().getEtichetta(), m.getValore(),
                m.getTipo().getUnita(), m.getRilevataIl(), m.getNote(), m.isFuoriSoglia());
    }
}

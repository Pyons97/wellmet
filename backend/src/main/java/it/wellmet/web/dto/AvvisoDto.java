package it.wellmet.web.dto;

import it.wellmet.domain.Avviso;
import it.wellmet.domain.Misurazione;
import it.wellmet.domain.TipoParametro;
import java.time.LocalDateTime;

public record AvvisoDto(Long id, Long pazienteId, String paziente, TipoParametro tipo, double valore, String unita,
                        String messaggio, boolean letto, LocalDateTime creatoIl) {

    public static AvvisoDto da(Avviso a) {
        Misurazione m = a.getMisurazione();
        return new AvvisoDto(a.getId(), m.getPaziente().getId(), m.getPaziente().getNomeCompleto(), m.getTipo(),
                m.getValore(), m.getTipo().getUnita(), a.getMessaggio(), a.isLetto(), a.getCreatoIl());
    }
}

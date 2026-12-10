package it.wellmet.web.dto;

import it.wellmet.domain.FasciaOraria;
import java.time.LocalDateTime;

public record FasciaDto(Long id, LocalDateTime inizio, LocalDateTime fine, boolean prenotata) {

    public static FasciaDto da(FasciaOraria f) {
        return new FasciaDto(f.getId(), f.getInizio(), f.getFine(), f.isPrenotata());
    }
}

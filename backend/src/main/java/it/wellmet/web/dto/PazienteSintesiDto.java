package it.wellmet.web.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Scheda sintetica di un paziente vista dal medico curante. */
public record PazienteSintesiDto(Long id, String nome, String cognome, String codiceFiscale, LocalDate dataNascita,
                                 int eta, String telefono, String email, LocalDateTime ultimaVisita,
                                 LocalDateTime prossimaVisita, long avvisiNonLetti) {
}

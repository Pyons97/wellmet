package it.wellmet.web.dto;

import it.wellmet.domain.TipoParametro;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/** Nuova misurazione. Se {@code rilevataIl} è assente si usa l'istante corrente. */
public record MisurazioneRequest(
        @NotNull(message = "Il tipo di parametro è obbligatorio") TipoParametro tipo,
        @NotNull(message = "Il valore è obbligatorio") Double valore,
        LocalDateTime rilevataIl,
        @Size(max = 300) String note) {
}

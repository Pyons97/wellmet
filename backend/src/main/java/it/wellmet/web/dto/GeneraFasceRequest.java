package it.wellmet.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

/** Richiesta del medico per aprire più fasce consecutive in una giornata (es. 9:00–13:00 ogni 30 minuti). */
public record GeneraFasceRequest(
        @NotNull(message = "La data è obbligatoria") LocalDate data,
        @NotNull(message = "L'ora di inizio è obbligatoria") LocalTime oraInizio,
        @NotNull(message = "L'ora di fine è obbligatoria") LocalTime oraFine,
        @Min(value = 10, message = "La durata minima di una visita è 10 minuti")
        @Max(value = 120, message = "La durata massima di una visita è 120 minuti") int durataMinuti) {
}

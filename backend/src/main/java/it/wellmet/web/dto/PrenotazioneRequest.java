package it.wellmet.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PrenotazioneRequest(
        @NotNull(message = "Selezionare una fascia oraria") Long fasciaId,
        @Size(max = 300, message = "Il motivo può contenere al massimo 300 caratteri") String motivo) {
}

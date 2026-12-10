package it.wellmet.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefertoRequest(
        @NotBlank(message = "La diagnosi è obbligatoria") @Size(max = 2000) String diagnosi,
        @Size(max = 2000) String terapia,
        @Size(max = 2000) String note) {
}

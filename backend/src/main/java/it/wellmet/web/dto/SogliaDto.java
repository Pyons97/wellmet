package it.wellmet.web.dto;

import it.wellmet.domain.SogliaAllerta;
import it.wellmet.domain.TipoParametro;
import jakarta.validation.constraints.NotNull;

/** Soglia di un parametro. Nel salvataggio, minimo e massimo entrambi vuoti significano "rimuovi la soglia". */
public record SogliaDto(@NotNull(message = "Il tipo di parametro è obbligatorio") TipoParametro tipo, String etichetta, String unita,
                        Double minimo, Double massimo, String medico) {

    public static SogliaDto da(SogliaAllerta s) {
        return new SogliaDto(s.getTipo(), s.getTipo().getEtichetta(), s.getTipo().getUnita(),
                s.getMinimo(), s.getMassimo(), s.getMedico().getNomeCompleto());
    }
}

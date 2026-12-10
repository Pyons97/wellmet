package it.wellmet.web.dto;

import it.wellmet.domain.TipoParametro;

public record TipoParametroDto(TipoParametro codice, String etichetta, String unita,
                               double minimoPlausibile, double massimoPlausibile) {

    public static TipoParametroDto da(TipoParametro t) {
        return new TipoParametroDto(t, t.getEtichetta(), t.getUnita(), t.getMinimoPlausibile(), t.getMassimoPlausibile());
    }
}

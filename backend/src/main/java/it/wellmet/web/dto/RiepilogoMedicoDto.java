package it.wellmet.web.dto;

/** Indicatori per la home del medico. */
public record RiepilogoMedicoDto(long visiteOggi, long visiteDaRefertare, long avvisiNonLetti,
                                 long pazientiSeguiti, long fasceLibereProssimi7Giorni) {
}

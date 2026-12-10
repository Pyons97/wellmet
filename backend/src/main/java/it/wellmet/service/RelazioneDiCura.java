package it.wellmet.service;

import it.wellmet.domain.StatoAppuntamento;
import it.wellmet.exception.RisorsaNonTrovataException;
import it.wellmet.repository.AppuntamentoRepository;
import org.springframework.stereotype.Component;

/**
 * Regola di riservatezza dei dati sanitari (principio di minimizzazione del GDPR):
 * un medico può consultare i dati di un paziente solo se esiste una relazione di cura,
 * cioè almeno una visita prenotata o svolta con lui.
 */
@Component
public class RelazioneDiCura {

    private final AppuntamentoRepository appuntamenti;

    public RelazioneDiCura(AppuntamentoRepository appuntamenti) {
        this.appuntamenti = appuntamenti;
    }

    public void verifica(Long medicoId, Long pazienteId) {
        boolean esiste = appuntamenti.existsByFasciaMedicoIdAndPazienteIdAndStatoNot(
                medicoId, pazienteId, StatoAppuntamento.ANNULLATO);
        if (!esiste) {
            // 404 e non 403: a chi non ha in cura il paziente non si rivela nemmeno che esista
            throw new RisorsaNonTrovataException("Paziente non trovato tra i tuoi assistiti");
        }
    }
}

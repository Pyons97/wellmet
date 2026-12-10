package it.wellmet.service;

import it.wellmet.domain.Avviso;
import it.wellmet.domain.Misurazione;
import it.wellmet.domain.SogliaAllerta;
import it.wellmet.repository.AvvisoRepository;
import it.wellmet.repository.SogliaAllertaRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Osservatore (pattern Observer) delle nuove misurazioni: confronta il valore con le soglie
 * impostate dai medici del paziente e, se una soglia è superata, genera un avviso per quel medico.
 * Il servizio che registra le misurazioni non conosce questa logica: si limita a pubblicare l'evento.
 */
@Component
public class ControlloSoglie {

    private final SogliaAllertaRepository soglie;
    private final AvvisoRepository avvisi;

    public ControlloSoglie(SogliaAllertaRepository soglie, AvvisoRepository avvisi) {
        this.soglie = soglie;
        this.avvisi = avvisi;
    }

    @EventListener
    public void suMisurazioneRegistrata(MisurazioneRegistrataEvent evento) {
        Misurazione misurazione = evento.misurazione();
        Long pazienteId = misurazione.getPaziente().getId();
        for (SogliaAllerta soglia : soglie.findByPazienteIdAndTipo(pazienteId, misurazione.getTipo())) {
            soglia.verifica(misurazione.getValore()).ifPresent(messaggio -> {
                avvisi.save(new Avviso(misurazione, soglia, messaggio, misurazione.getRilevataIl()));
                misurazione.segnalaFuoriSoglia();
            });
        }
    }
}

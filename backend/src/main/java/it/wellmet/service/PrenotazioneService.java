package it.wellmet.service;

import it.wellmet.domain.Appuntamento;
import it.wellmet.domain.FasciaOraria;
import it.wellmet.domain.Paziente;
import it.wellmet.exception.OperazioneNonConsentitaException;
import it.wellmet.exception.RisorsaNonTrovataException;
import it.wellmet.repository.AppuntamentoRepository;
import it.wellmet.repository.FasciaOrariaRepository;
import it.wellmet.repository.PazienteRepository;
import it.wellmet.web.dto.AppuntamentoDto;
import it.wellmet.web.dto.PrenotazioneRequest;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Prenotazione e annullamento delle visite da parte del paziente. */
@Service
public class PrenotazioneService {

    private final PazienteRepository pazienti;
    private final FasciaOrariaRepository fasce;
    private final AppuntamentoRepository appuntamenti;
    private final Clock clock;

    public PrenotazioneService(PazienteRepository pazienti, FasciaOrariaRepository fasce,
                               AppuntamentoRepository appuntamenti, Clock clock) {
        this.pazienti = pazienti;
        this.fasce = fasce;
        this.appuntamenti = appuntamenti;
        this.clock = clock;
    }

    @Transactional
    public AppuntamentoDto prenota(Long pazienteId, PrenotazioneRequest richiesta) {
        LocalDateTime adesso = LocalDateTime.now(clock);
        Paziente paziente = pazienti.findById(pazienteId)
                .orElseThrow(() -> new RisorsaNonTrovataException("Paziente non trovato"));
        FasciaOraria fascia = fasce.findById(richiesta.fasciaId())
                .orElseThrow(() -> new RisorsaNonTrovataException("Fascia oraria non trovata"));
        if (appuntamenti.pazienteHaVisitaSovrapposta(pazienteId, fascia.getInizio(), fascia.getFine())) {
            throw new OperazioneNonConsentitaException("Hai già un'altra visita prenotata nello stesso orario");
        }
        // Il costruttore occupa la fascia: se è già prenotata o passata viene sollevata un'eccezione.
        Appuntamento appuntamento = new Appuntamento(paziente, fascia, testoOpzionale(richiesta.motivo()), adesso);
        // saveAndFlush forza subito la scrittura: un conflitto di versione sulla fascia emerge qui (HTTP 409).
        return AppuntamentoDto.da(appuntamenti.saveAndFlush(appuntamento), adesso);
    }

    @Transactional
    public AppuntamentoDto annulla(Long pazienteId, Long appuntamentoId) {
        LocalDateTime adesso = LocalDateTime.now(clock);
        Appuntamento appuntamento = appuntamenti.findById(appuntamentoId)
                .filter(a -> a.getPaziente().getId().equals(pazienteId))
                .orElseThrow(() -> new RisorsaNonTrovataException("Appuntamento non trovato"));
        appuntamento.annulla(adesso);
        return AppuntamentoDto.da(appuntamento, adesso);
    }

    @Transactional(readOnly = true)
    public List<AppuntamentoDto> appuntamentiDelPaziente(Long pazienteId) {
        LocalDateTime adesso = LocalDateTime.now(clock);
        return appuntamenti.findByPaziente(pazienteId).stream().map(a -> AppuntamentoDto.da(a, adesso)).toList();
    }

    private static String testoOpzionale(String testo) {
        return testo == null || testo.isBlank() ? null : testo.trim();
    }
}

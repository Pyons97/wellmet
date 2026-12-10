package it.wellmet.service;

import it.wellmet.domain.Appuntamento;
import it.wellmet.domain.FasciaOraria;
import it.wellmet.domain.Medico;
import it.wellmet.domain.Referto;
import it.wellmet.domain.StatoAppuntamento;
import it.wellmet.exception.DatiNonValidiException;
import it.wellmet.exception.OperazioneNonConsentitaException;
import it.wellmet.exception.RisorsaNonTrovataException;
import it.wellmet.repository.AppuntamentoRepository;
import it.wellmet.repository.AvvisoRepository;
import it.wellmet.repository.FasciaOrariaRepository;
import it.wellmet.repository.MedicoRepository;
import it.wellmet.repository.RefertoRepository;
import it.wellmet.web.dto.AppuntamentoDto;
import it.wellmet.web.dto.FasciaDto;
import it.wellmet.web.dto.GeneraFasceRequest;
import it.wellmet.web.dto.RefertoDto;
import it.wellmet.web.dto.RefertoRequest;
import it.wellmet.web.dto.RiepilogoMedicoDto;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gestione dell'agenda del medico: disponibilità, visite e chiusura con referto. */
@Service
public class AgendaMedicoService {

    private static final int GIORNI_MASSIMI_INTERVALLO = 92;

    private final MedicoRepository medici;
    private final FasciaOrariaRepository fasce;
    private final AppuntamentoRepository appuntamenti;
    private final RefertoRepository referti;
    private final AvvisoRepository avvisi;
    private final Clock clock;

    public AgendaMedicoService(MedicoRepository medici, FasciaOrariaRepository fasce,
                               AppuntamentoRepository appuntamenti, RefertoRepository referti,
                               AvvisoRepository avvisi, Clock clock) {
        this.medici = medici;
        this.fasce = fasce;
        this.appuntamenti = appuntamenti;
        this.referti = referti;
        this.avvisi = avvisi;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<AppuntamentoDto> agenda(Long medicoId, LocalDate dal, LocalDate al) {
        LocalDateTime adesso = LocalDateTime.now(clock);
        LocalDate inizio = dal != null ? dal : adesso.toLocalDate();
        LocalDate fine = al != null ? al : inizio.plusDays(7);
        verificaIntervallo(inizio, fine);
        return appuntamenti.findAgendaMedico(medicoId, inizio.atStartOfDay(), fine.plusDays(1).atStartOfDay())
                .stream().map(a -> AppuntamentoDto.da(a, adesso)).toList();
    }

    @Transactional(readOnly = true)
    public List<FasciaDto> fasce(Long medicoId, LocalDate dal, LocalDate al) {
        LocalDate inizio = dal != null ? dal : LocalDate.now(clock);
        LocalDate fine = al != null ? al : inizio.plusDays(14);
        verificaIntervallo(inizio, fine);
        return fasce.findByMedicoIdAndInizioBetweenOrderByInizio(medicoId, inizio.atStartOfDay(),
                fine.plusDays(1).atStartOfDay()).stream().map(FasciaDto::da).toList();
    }

    /**
     * Apre fasce consecutive di durata fissa nella giornata indicata.
     * Gli orari già passati o sovrapposti a fasce esistenti vengono saltati.
     */
    @Transactional
    public List<FasciaDto> generaFasce(Long medicoId, GeneraFasceRequest r) {
        if (!r.oraFine().isAfter(r.oraInizio())) {
            throw new DatiNonValidiException("L'ora di fine deve essere successiva all'ora di inizio");
        }
        LocalDateTime adesso = LocalDateTime.now(clock);
        if (r.data().isBefore(adesso.toLocalDate())) {
            throw new DatiNonValidiException("Non è possibile aprire disponibilità in una data passata");
        }
        Medico medico = medici.findById(medicoId)
                .orElseThrow(() -> new RisorsaNonTrovataException("Medico non trovato"));

        List<FasciaOraria> nuove = new ArrayList<>();
        LocalDateTime limite = r.data().atTime(r.oraFine());
        LocalDateTime inizio = r.data().atTime(r.oraInizio());
        while (!inizio.plusMinutes(r.durataMinuti()).isAfter(limite)) {
            LocalDateTime fine = inizio.plusMinutes(r.durataMinuti());
            if (inizio.isAfter(adesso) && !fasce.esisteSovrapposizione(medicoId, inizio, fine)) {
                nuove.add(new FasciaOraria(medico, inizio, fine));
            }
            inizio = fine;
        }
        if (nuove.isEmpty()) {
            throw new OperazioneNonConsentitaException(
                    "Nessuna fascia creata: gli orari indicati sono già passati o già coperti da altre disponibilità");
        }
        return fasce.saveAll(nuove).stream().map(FasciaDto::da).toList();
    }

    @Transactional
    public void eliminaFascia(Long medicoId, Long fasciaId) {
        FasciaOraria fascia = fasce.findById(fasciaId)
                .filter(f -> f.getMedico().getId().equals(medicoId))
                .orElseThrow(() -> new RisorsaNonTrovataException("Fascia oraria non trovata"));
        if (fascia.isPrenotata()) {
            throw new OperazioneNonConsentitaException("La fascia è già prenotata da un paziente e non può essere eliminata");
        }
        if (appuntamenti.existsByFasciaId(fasciaId)) {
            throw new OperazioneNonConsentitaException(
                    "La fascia è collegata allo storico di un appuntamento annullato e non può essere eliminata");
        }
        fasce.delete(fascia);
    }

    @Transactional
    public RefertoDto emettiReferto(Long medicoId, Long appuntamentoId, RefertoRequest r) {
        Appuntamento appuntamento = appuntamenti.findById(appuntamentoId)
                .filter(a -> a.getMedico().getId().equals(medicoId))
                .orElseThrow(() -> new RisorsaNonTrovataException("Appuntamento non trovato"));
        Referto referto = appuntamento.completa(r.diagnosi().trim(), testoOpzionale(r.terapia()),
                testoOpzionale(r.note()), LocalDateTime.now(clock));
        return RefertoDto.da(referti.save(referto));
    }

    @Transactional(readOnly = true)
    public RiepilogoMedicoDto riepilogo(Long medicoId) {
        LocalDateTime adesso = LocalDateTime.now(clock);
        LocalDate oggi = adesso.toLocalDate();
        long visiteOggi = appuntamenti.findAgendaMedico(medicoId, oggi.atStartOfDay(), oggi.plusDays(1).atStartOfDay())
                .stream().filter(a -> a.getStato() != StatoAppuntamento.ANNULLATO).count();
        long daRefertare = appuntamenti.findAgendaMedico(medicoId, oggi.minusDays(30).atStartOfDay(), adesso)
                .stream().filter(a -> a.getStato() == StatoAppuntamento.PRENOTATO).count();
        long avvisiNonLetti = avvisi.countBySogliaMedicoIdAndLettoFalse(medicoId);
        long pazienti = appuntamenti.findPazientiDelMedico(medicoId, StatoAppuntamento.ANNULLATO).size();
        long fasceLibere = fasce.findByMedicoIdAndPrenotataFalseAndInizioBetweenOrderByInizio(
                medicoId, adesso, adesso.plusDays(7)).size();
        return new RiepilogoMedicoDto(visiteOggi, daRefertare, avvisiNonLetti, pazienti, fasceLibere);
    }

    private static void verificaIntervallo(LocalDate dal, LocalDate al) {
        if (al.isBefore(dal) || dal.plusDays(GIORNI_MASSIMI_INTERVALLO).isBefore(al)) {
            throw new DatiNonValidiException("Intervallo di date non valido (massimo 3 mesi)");
        }
    }

    private static String testoOpzionale(String testo) {
        return testo == null || testo.isBlank() ? null : testo.trim();
    }
}

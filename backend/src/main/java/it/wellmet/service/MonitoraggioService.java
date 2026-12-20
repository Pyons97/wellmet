package it.wellmet.service;

import it.wellmet.domain.Appuntamento;
import it.wellmet.domain.Avviso;
import it.wellmet.domain.Medico;
import it.wellmet.domain.Misurazione;
import it.wellmet.domain.Paziente;
import it.wellmet.domain.SogliaAllerta;
import it.wellmet.domain.StatoAppuntamento;
import it.wellmet.domain.TipoParametro;
import it.wellmet.exception.DatiNonValidiException;
import it.wellmet.exception.RisorsaNonTrovataException;
import it.wellmet.repository.AppuntamentoRepository;
import it.wellmet.repository.AvvisoRepository;
import it.wellmet.repository.MedicoRepository;
import it.wellmet.repository.MisurazioneRepository;
import it.wellmet.repository.PazienteRepository;
import it.wellmet.repository.RefertoRepository;
import it.wellmet.repository.SogliaAllertaRepository;
import it.wellmet.web.dto.AvvisoDto;
import it.wellmet.web.dto.MisurazioneDto;
import it.wellmet.web.dto.MisurazioneRequest;
import it.wellmet.web.dto.PazienteSintesiDto;
import it.wellmet.web.dto.RefertoDto;
import it.wellmet.web.dto.SogliaDto;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Monitoraggio della salute a distanza e fascicolo del paziente: il paziente registra i propri parametri
 * e consulta i referti, il medico curante osserva l'andamento, imposta le soglie e riceve gli avvisi.
 */
@Service
public class MonitoraggioService {

    private final PazienteRepository pazienti;
    private final MedicoRepository medici;
    private final MisurazioneRepository misurazioni;
    private final SogliaAllertaRepository soglie;
    private final AvvisoRepository avvisi;
    private final AppuntamentoRepository appuntamenti;
    private final RefertoRepository referti;
    private final RelazioneDiCura relazioneDiCura;
    private final ApplicationEventPublisher eventi;
    private final Clock clock;

    public MonitoraggioService(PazienteRepository pazienti, MedicoRepository medici, MisurazioneRepository misurazioni,
                               SogliaAllertaRepository soglie, AvvisoRepository avvisi,
                               AppuntamentoRepository appuntamenti, RefertoRepository referti,
                               RelazioneDiCura relazioneDiCura, ApplicationEventPublisher eventi, Clock clock) {
        this.pazienti = pazienti;
        this.medici = medici;
        this.misurazioni = misurazioni;
        this.soglie = soglie;
        this.avvisi = avvisi;
        this.appuntamenti = appuntamenti;
        this.referti = referti;
        this.relazioneDiCura = relazioneDiCura;
        this.eventi = eventi;
        this.clock = clock;
    }

    // ------------------------------------------------------------------ lato paziente

    @Transactional
    public MisurazioneDto registraMisurazione(Long pazienteId, MisurazioneRequest r) {
        LocalDateTime adesso = LocalDateTime.now(clock);
        Paziente paziente = pazienti.findById(pazienteId)
                .orElseThrow(() -> new RisorsaNonTrovataException("Paziente non trovato"));
        LocalDateTime rilevataIl = r.rilevataIl() != null ? r.rilevataIl() : adesso;
        if (rilevataIl.isAfter(adesso.plusMinutes(5))) {
            throw new DatiNonValidiException("La data di rilevazione non può essere nel futuro");
        }
        TipoParametro tipo = r.tipo();
        if (!tipo.isValorePlausibile(r.valore())) {
            throw new DatiNonValidiException(String.format(
                    "Il valore inserito per %s non è plausibile: deve essere compreso tra %s e %s %s",
                    tipo.getEtichetta().toLowerCase(), numero(tipo.getMinimoPlausibile()),
                    numero(tipo.getMassimoPlausibile()), tipo.getUnita()));
        }
        String note = r.note() == null || r.note().isBlank() ? null : r.note().trim();
        Misurazione misurazione = misurazioni.save(new Misurazione(paziente, tipo, r.valore(), rilevataIl, note));
        // Gli osservatori (ControlloSoglie) reagiscono all'evento all'interno della stessa transazione.
        eventi.publishEvent(new MisurazioneRegistrataEvent(misurazione));
        return MisurazioneDto.da(misurazione);
    }

    @Transactional(readOnly = true)
    public List<MisurazioneDto> misurazioniDelPaziente(Long pazienteId, TipoParametro tipo) {
        List<Misurazione> elenco = tipo == null
                ? misurazioni.findByPazienteIdOrderByRilevataIlAsc(pazienteId)
                : misurazioni.findByPazienteIdAndTipoOrderByRilevataIlAsc(pazienteId, tipo);
        return elenco.stream().map(MisurazioneDto::da).toList();
    }

    /** Il paziente vede gli obiettivi fissati dai suoi medici, così sa quali valori tenere sotto controllo. */
    @Transactional(readOnly = true)
    public List<SogliaDto> soglieDelPaziente(Long pazienteId) {
        return soglie.findByPaziente(pazienteId).stream().map(SogliaDto::da).toList();
    }

    @Transactional(readOnly = true)
    public List<RefertoDto> refertiDelPaziente(Long pazienteId) {
        return referti.findByPaziente(pazienteId).stream().map(RefertoDto::da).toList();
    }

    @Transactional(readOnly = true)
    public RefertoDto refertoDelPaziente(Long pazienteId, Long refertoId) {
        return referti.findByPaziente(pazienteId).stream()
                .filter(r -> r.getId().equals(refertoId))
                .findFirst()
                .map(RefertoDto::da)
                .orElseThrow(() -> new RisorsaNonTrovataException("Referto non trovato"));
    }

    // ------------------------------------------------------------------ lato medico

    @Transactional(readOnly = true)
    public List<PazienteSintesiDto> pazientiDelMedico(Long medicoId) {
        return appuntamenti.findPazientiDelMedico(medicoId, StatoAppuntamento.ANNULLATO).stream()
                .map(p -> sintesi(medicoId, p))
                .sorted(Comparator.comparingLong(PazienteSintesiDto::avvisiNonLetti).reversed()
                        .thenComparing(PazienteSintesiDto::cognome))
                .toList();
    }

    @Transactional(readOnly = true)
    public PazienteSintesiDto pazientePerMedico(Long medicoId, Long pazienteId) {
        relazioneDiCura.verifica(medicoId, pazienteId);
        return sintesi(medicoId, pazienti.getReferenceById(pazienteId));
    }

    @Transactional(readOnly = true)
    public List<MisurazioneDto> misurazioniPerMedico(Long medicoId, Long pazienteId, TipoParametro tipo) {
        relazioneDiCura.verifica(medicoId, pazienteId);
        return misurazioniDelPaziente(pazienteId, tipo);
    }

    @Transactional(readOnly = true)
    public List<RefertoDto> refertiPerMedico(Long medicoId, Long pazienteId) {
        relazioneDiCura.verifica(medicoId, pazienteId);
        return refertiDelPaziente(pazienteId);
    }

    @Transactional(readOnly = true)
    public List<SogliaDto> soglieImpostate(Long medicoId, Long pazienteId) {
        relazioneDiCura.verifica(medicoId, pazienteId);
        return soglie.findByMedicoIdAndPazienteId(medicoId, pazienteId).stream().map(SogliaDto::da).toList();
    }

    /**
     * Aggiorna le soglie del medico per il paziente: per ogni tipo indicato la soglia viene creata,
     * modificata oppure rimossa (se minimo e massimo sono entrambi vuoti).
     */
    @Transactional
    public List<SogliaDto> aggiornaSoglie(Long medicoId, Long pazienteId, List<SogliaDto> nuove) {
        relazioneDiCura.verifica(medicoId, pazienteId);
        Medico medico = medici.getReferenceById(medicoId);
        Paziente paziente = pazienti.getReferenceById(pazienteId);
        Map<TipoParametro, SogliaAllerta> esistenti = soglie.findByMedicoIdAndPazienteId(medicoId, pazienteId).stream()
                .collect(Collectors.toMap(SogliaAllerta::getTipo, Function.identity()));
        Set<TipoParametro> indicati = EnumSet.noneOf(TipoParametro.class);
        for (SogliaDto s : nuove) {
            if (!indicati.add(s.tipo())) {
                throw new DatiNonValidiException("Il parametro " + s.tipo().getEtichetta().toLowerCase()
                        + " compare più di una volta: indica una sola soglia per parametro");
            }
        }

        for (SogliaDto s : nuove) {
            SogliaAllerta esistente = esistenti.get(s.tipo());
            boolean daRimuovere = s.minimo() == null && s.massimo() == null;
            if (daRimuovere) {
                if (esistente != null) {
                    if (avvisi.existsBySogliaId(esistente.getId())) {
                        throw new DatiNonValidiException("La soglia di " + s.tipo().getEtichetta().toLowerCase()
                                + " ha già generato avvisi: modificane i limiti invece di rimuoverla");
                    }
                    soglie.delete(esistente);
                }
            } else if (esistente != null) {
                esistente.aggiorna(s.minimo(), s.massimo());
            } else {
                soglie.save(new SogliaAllerta(medico, paziente, s.tipo(), s.minimo(), s.massimo()));
            }
        }
        soglie.flush();
        return soglie.findByMedicoIdAndPazienteId(medicoId, pazienteId).stream().map(SogliaDto::da).toList();
    }

    @Transactional(readOnly = true)
    public List<AvvisoDto> avvisi(Long medicoId, boolean soloNonLetti) {
        return avvisi.findPerMedico(medicoId, soloNonLetti).stream().map(AvvisoDto::da).toList();
    }

    @Transactional
    public AvvisoDto segnaAvvisoLetto(Long medicoId, Long avvisoId) {
        Avviso avviso = avvisi.findByIdAndSogliaMedicoId(avvisoId, medicoId)
                .orElseThrow(() -> new RisorsaNonTrovataException("Avviso non trovato"));
        avviso.segnaComeLetto();
        return AvvisoDto.da(avviso);
    }

    private PazienteSintesiDto sintesi(Long medicoId, Paziente p) {
        LocalDateTime adesso = LocalDateTime.now(clock);
        List<Appuntamento> storico = appuntamenti.findStoricoMedicoPaziente(medicoId, p.getId(), StatoAppuntamento.ANNULLATO);
        LocalDateTime ultima = storico.stream().map(a -> a.getFascia().getInizio())
                .filter(d -> !d.isAfter(adesso)).max(Comparator.naturalOrder()).orElse(null);
        LocalDateTime prossima = storico.stream().map(a -> a.getFascia().getInizio())
                .filter(d -> d.isAfter(adesso)).min(Comparator.naturalOrder()).orElse(null);
        long nonLetti = avvisi.countBySogliaMedicoIdAndMisurazionePazienteIdAndLettoFalse(medicoId, p.getId());
        return new PazienteSintesiDto(p.getId(), p.getNome(), p.getCognome(), p.getCodiceFiscale(), p.getDataNascita(),
                p.getEta(adesso.toLocalDate()), p.getTelefono(), p.getEmail(), ultima, prossima, nonLetti);
    }

    private static String numero(double n) {
        return n == Math.rint(n) ? String.valueOf((long) n) : String.valueOf(n);
    }
}

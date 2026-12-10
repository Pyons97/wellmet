package it.wellmet.service;

import it.wellmet.domain.Medico;
import it.wellmet.domain.TipoParametro;
import it.wellmet.exception.DatiNonValidiException;
import it.wellmet.exception.RisorsaNonTrovataException;
import it.wellmet.repository.FasciaOrariaRepository;
import it.wellmet.repository.MedicoRepository;
import it.wellmet.repository.SpecializzazioneRepository;
import it.wellmet.web.dto.FasciaDto;
import it.wellmet.web.dto.MedicoDto;
import it.wellmet.web.dto.SpecializzazioneDto;
import it.wellmet.web.dto.TipoParametroDto;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Informazioni sull'offerta del centro: specialità, medici e disponibilità. */
@Service
@Transactional(readOnly = true)
public class CatalogoService {

    private static final int GIORNI_MASSIMI_RICERCA = 60;

    private final SpecializzazioneRepository specializzazioni;
    private final MedicoRepository medici;
    private final FasciaOrariaRepository fasce;
    private final Clock clock;

    public CatalogoService(SpecializzazioneRepository specializzazioni, MedicoRepository medici,
                           FasciaOrariaRepository fasce, Clock clock) {
        this.specializzazioni = specializzazioni;
        this.medici = medici;
        this.fasce = fasce;
        this.clock = clock;
    }

    public List<SpecializzazioneDto> specializzazioni() {
        return specializzazioni.findAllByOrderByNomeAsc().stream().map(SpecializzazioneDto::da).toList();
    }

    public List<MedicoDto> medici(Long specializzazioneId) {
        List<Medico> elenco = specializzazioneId == null
                ? medici.findAllConSpecializzazione()
                : medici.findBySpecializzazione(specializzazioneId);
        return elenco.stream().map(MedicoDto::da).toList();
    }

    /** Fasce ancora libere e future di un medico nel periodo indicato (di default le prossime due settimane). */
    public List<FasciaDto> fasceLibere(Long medicoId, LocalDate dal, LocalDate al) {
        if (!medici.existsById(medicoId)) {
            throw new RisorsaNonTrovataException("Medico non trovato");
        }
        LocalDateTime adesso = LocalDateTime.now(clock);
        LocalDate inizio = dal != null ? dal : adesso.toLocalDate();
        LocalDate fine = al != null ? al : inizio.plusDays(14);
        if (fine.isBefore(inizio) || ChronoUnit.DAYS.between(inizio, fine) > GIORNI_MASSIMI_RICERCA) {
            throw new DatiNonValidiException("Intervallo di date non valido (massimo " + GIORNI_MASSIMI_RICERCA + " giorni)");
        }
        LocalDateTime da = inizio.atStartOfDay().isBefore(adesso) ? adesso : inizio.atStartOfDay();
        return fasce.findByMedicoIdAndPrenotataFalseAndInizioBetweenOrderByInizio(
                        medicoId, da, fine.plusDays(1).atStartOfDay())
                .stream().map(FasciaDto::da).toList();
    }

    public List<TipoParametroDto> parametri() {
        return Arrays.stream(TipoParametro.values()).map(TipoParametroDto::da).toList();
    }
}

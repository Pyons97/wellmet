package it.wellmet.config;

import it.wellmet.domain.Appuntamento;
import it.wellmet.domain.Avviso;
import it.wellmet.domain.FasciaOraria;
import it.wellmet.domain.Medico;
import it.wellmet.domain.Paziente;
import it.wellmet.domain.SogliaAllerta;
import it.wellmet.domain.Specializzazione;
import it.wellmet.domain.TipoParametro;
import it.wellmet.repository.AppuntamentoRepository;
import it.wellmet.repository.AvvisoRepository;
import it.wellmet.repository.FasciaOrariaRepository;
import it.wellmet.repository.MedicoRepository;
import it.wellmet.repository.PazienteRepository;
import it.wellmet.repository.RefertoRepository;
import it.wellmet.repository.SogliaAllertaRepository;
import it.wellmet.repository.SpecializzazioneRepository;
import it.wellmet.service.MonitoraggioService;
import it.wellmet.web.dto.MisurazioneRequest;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Popola il database all'avvio con dati di fantasia del Centro Medico Aurora, così l'applicazione
 * è subito dimostrabile: medici con agenda, pazienti con storico di visite, referti e misurazioni.
 * Le date sono calcolate rispetto al giorno di avvio, quindi i dati restano sempre "attuali".
 * Si disattiva con la proprietà wellmet.demo.carica-dati=false.
 */
@Component
@ConditionalOnProperty(name = "wellmet.demo.carica-dati", havingValue = "true")
public class DatiDimostrativi implements CommandLineRunner {

    /** Password degli account dimostrativi (solo per l'ambiente di sviluppo). */
    public static final String PASSWORD_MEDICI = "Medico2026!";
    public static final String PASSWORD_PAZIENTI = "Paziente2026!";

    private static final Logger log = LoggerFactory.getLogger(DatiDimostrativi.class);

    private final SpecializzazioneRepository specializzazioni;
    private final MedicoRepository medici;
    private final PazienteRepository pazienti;
    private final FasciaOrariaRepository fasce;
    private final AppuntamentoRepository appuntamenti;
    private final RefertoRepository referti;
    private final SogliaAllertaRepository soglie;
    private final AvvisoRepository avvisi;
    private final MonitoraggioService monitoraggio;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final Random casuale = new Random(2026); // seme fisso: dati sempre uguali a ogni avvio

    public DatiDimostrativi(SpecializzazioneRepository specializzazioni, MedicoRepository medici,
                            PazienteRepository pazienti, FasciaOrariaRepository fasce,
                            AppuntamentoRepository appuntamenti, RefertoRepository referti,
                            SogliaAllertaRepository soglie, AvvisoRepository avvisi,
                            MonitoraggioService monitoraggio, PasswordEncoder passwordEncoder, Clock clock) {
        this.specializzazioni = specializzazioni;
        this.medici = medici;
        this.pazienti = pazienti;
        this.fasce = fasce;
        this.appuntamenti = appuntamenti;
        this.referti = referti;
        this.soglie = soglie;
        this.avvisi = avvisi;
        this.monitoraggio = monitoraggio;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (medici.count() > 0) {
            return;
        }
        LocalDate oggi = LocalDate.now(clock);

        // --- Specialità
        Specializzazione cardiologia = specializzazioni.save(new Specializzazione("Cardiologia",
                "Prevenzione, diagnosi e cura delle malattie del cuore e dei vasi sanguigni"));
        Specializzazione diabetologia = specializzazioni.save(new Specializzazione("Diabetologia",
                "Diagnosi e gestione del diabete e delle malattie del metabolismo"));
        Specializzazione dermatologia = specializzazioni.save(new Specializzazione("Dermatologia",
                "Malattie della pelle, controllo dei nei e dermatologia estetica"));
        Specializzazione medicinaGenerale = specializzazioni.save(new Specializzazione("Medicina generale",
                "Visite di base, check-up e certificazioni"));
        Specializzazione ortopedia = specializzazioni.save(new Specializzazione("Ortopedia",
                "Patologie di ossa, articolazioni, muscoli e tendini"));

        // --- Medici
        String pwdMedici = passwordEncoder.encode(PASSWORD_MEDICI);
        Medico ferri = medici.save(new Medico("elena.ferri@aurora.example", pwdMedici, "Dott.ssa", "Elena", "Ferri",
                cardiologia, "Cardiologa con esperienza ventennale nella gestione dell'ipertensione e dello scompenso cardiaco."));
        Medico bellini = medici.save(new Medico("marco.bellini@aurora.example", pwdMedici, "Dott.", "Marco", "Bellini",
                diabetologia, "Diabetologo, si occupa di diabete di tipo 2 e di educazione terapeutica del paziente."));
        Medico santoro = medici.save(new Medico("giulia.santoro@aurora.example", pwdMedici, "Dott.ssa", "Giulia", "Santoro",
                dermatologia, "Dermatologa, esperta in dermatoscopia digitale e prevenzione del melanoma."));
        Medico moretti = medici.save(new Medico("luca.moretti@aurora.example", pwdMedici, "Dott.", "Luca", "Moretti",
                medicinaGenerale, "Medico internista, segue check-up e percorsi di prevenzione."));
        Medico gallo = medici.save(new Medico("andrea.gallo@aurora.example", pwdMedici, "Dott.", "Andrea", "Gallo",
                ortopedia, "Ortopedico, specializzato in traumatologia sportiva e patologie della colonna."));

        // --- Pazienti
        String pwdPazienti = passwordEncoder.encode(PASSWORD_PAZIENTI);
        Paziente rossi = pazienti.save(new Paziente("mario.rossi@example.com", pwdPazienti, "Mario", "Rossi",
                "RSSMRA62C15H501Z", LocalDate.of(1962, 3, 15), "+39 333 1234567"));
        Paziente bianchi = pazienti.save(new Paziente("anna.bianchi@example.com", pwdPazienti, "Anna", "Bianchi",
                "BNCNNA85M52F205K", LocalDate.of(1985, 8, 12), "+39 347 7654321"));
        Paziente verdi = pazienti.save(new Paziente("paolo.verdi@example.com", pwdPazienti, "Paolo", "Verdi",
                "VRDPLA78T10L219Q", LocalDate.of(1978, 12, 10), null));

        // --- Disponibilità future (prossime due settimane, giorni feriali)
        generaDisponibilita(ferri, oggi, LocalTime.of(9, 0), LocalTime.of(13, 0), 30);
        generaDisponibilita(bellini, oggi, LocalTime.of(14, 30), LocalTime.of(18, 30), 30);
        generaDisponibilita(santoro, oggi, LocalTime.of(9, 0), LocalTime.of(12, 0), 20);
        generaDisponibilita(moretti, oggi, LocalTime.of(8, 30), LocalTime.of(12, 30), 20);
        generaDisponibilita(gallo, oggi, LocalTime.of(15, 0), LocalTime.of(19, 0), 30);

        // --- Storico visite con referto
        visitaRefertata(ferri, rossi, oggi.minusDays(28).atTime(10, 0), "Controllo pressione arteriosa",
                "Ipertensione arteriosa di grado 1. ECG nei limiti, nessun segno di danno d'organo.",
                "Ramipril 5 mg, 1 compressa al mattino. Dieta iposodica e attività fisica aerobica 30 minuti al giorno.",
                "Si attiva il monitoraggio domiciliare della pressione tramite WellMet: misurare ogni mattina. Controllo tra un mese.");
        visitaRefertata(bellini, rossi, oggi.minusDays(14).atTime(15, 0), "Glicemia alta agli esami del sangue",
                "Alterata glicemia a digiuno (IFG), emoglobina glicata 6,1%. Quadro di prediabete.",
                "Nessuna terapia farmacologica. Riduzione degli zuccheri semplici e calo ponderale del 5%.",
                "Registrare la glicemia a digiuno a giorni alterni. Rivalutazione tra tre mesi.");
        visitaRefertata(santoro, bianchi, oggi.minusDays(20).atTime(9, 20), "Controllo nei",
                "Mappatura dei nevi con dermatoscopio: lesioni benigne, nessun segno di atipia.",
                null, "Controllo annuale consigliato. Usare protezione solare alta in estate.");
        visitaRefertata(moretti, verdi, oggi.minusDays(35).atTime(9, 10), "Check-up annuale",
                "Buono stato di salute generale. Lieve sovrappeso (BMI 26,4).",
                null, "Consigliata attività fisica regolare. Esami del sangue di routine tra un anno.");

        // --- Visita svolta ma ancora da refertare (per mostrare la chiusura della visita)
        visitaSvolta(ferri, rossi, giornoFerialePrecedente(oggi).atTime(11, 0), "Controllo a un mese dall'inizio della terapia");
        visitaSvolta(ferri, bianchi, oggi.atTime(9, 0), "Palpitazioni occasionali");

        // --- Visite future
        visitaFutura(ferri, verdi, oggi.atTime(12, 0), "Dolore toracico da sforzo");
        visitaFutura(ferri, rossi, giornoFeriale(oggi.plusDays(3)).atTime(10, 30), "Controllo pressione");
        visitaFutura(moretti, rossi, giornoFeriale(oggi.plusDays(6)).atTime(9, 10), "Certificato attività sportiva");
        visitaFutura(bellini, verdi, giornoFeriale(oggi.plusDays(2)).atTime(16, 0), "Glicemia alta");
        visitaFutura(gallo, bianchi, giornoFeriale(oggi.plusDays(5)).atTime(17, 30), "Dolore al ginocchio dopo la corsa");

        // --- Soglie di allerta impostate dai medici curanti
        soglie.save(new SogliaAllerta(ferri, rossi, TipoParametro.PRESSIONE_SISTOLICA, 90.0, 140.0));
        soglie.save(new SogliaAllerta(ferri, rossi, TipoParametro.PRESSIONE_DIASTOLICA, 60.0, 90.0));
        soglie.save(new SogliaAllerta(ferri, rossi, TipoParametro.FREQUENZA_CARDIACA, 50.0, 100.0));
        soglie.save(new SogliaAllerta(bellini, rossi, TipoParametro.GLICEMIA, 70.0, 130.0));

        // --- Diario della salute: passa dal servizio, così le soglie generano gli avvisi come in esercizio
        generaMisurazioniRossi(rossi, oggi);
        generaMisurazioniBianchi(bianchi, oggi);

        // Gli avvisi più vecchi di due giorni risultano già letti dal medico
        LocalDateTime limiteLetti = oggi.minusDays(2).atStartOfDay();
        avvisi.findAll().stream()
                .filter(a -> a.getCreatoIl().isBefore(limiteLetti))
                .forEach(Avviso::segnaComeLetto);

        log.info("Dati dimostrativi caricati: {} medici, {} pazienti, {} fasce orarie, {} appuntamenti, {} avvisi",
                medici.count(), pazienti.count(), fasce.count(), appuntamenti.count(), avvisi.count());
    }

    private void generaDisponibilita(Medico medico, LocalDate dal, LocalTime oraInizio, LocalTime oraFine, int minuti) {
        List<FasciaOraria> nuove = new ArrayList<>();
        for (LocalDate giorno = dal; giorno.isBefore(dal.plusDays(15)); giorno = giorno.plusDays(1)) {
            if (isFineSettimana(giorno)) {
                continue;
            }
            for (LocalDateTime t = giorno.atTime(oraInizio); !t.plusMinutes(minuti).isAfter(giorno.atTime(oraFine));
                 t = t.plusMinutes(minuti)) {
                nuove.add(new FasciaOraria(medico, t, t.plusMinutes(minuti)));
            }
        }
        fasce.saveAll(nuove);
    }

    /** Restituisce la fascia del medico che inizia all'orario indicato, creandola se non esiste. */
    private FasciaOraria fascia(Medico medico, LocalDateTime inizio) {
        return fasce.findByMedicoIdAndInizioBetweenOrderByInizio(medico.getId(), inizio, inizio).stream()
                .findFirst()
                .orElseGet(() -> fasce.save(new FasciaOraria(medico, inizio, inizio.plusMinutes(30))));
    }

    /** La prenotazione risale a qualche giorno prima della visita. */
    private Appuntamento prenota(Medico medico, Paziente paziente, LocalDateTime inizio, String motivo) {
        FasciaOraria fascia = fascia(medico, inizio);
        return appuntamenti.save(new Appuntamento(paziente, fascia, motivo, inizio.minusDays(5)));
    }

    private void visitaRefertata(Medico medico, Paziente paziente, LocalDateTime inizio, String motivo,
                                 String diagnosi, String terapia, String note) {
        Appuntamento appuntamento = prenota(medico, paziente, inizio, motivo);
        referti.save(appuntamento.completa(diagnosi, terapia, note, inizio.plusMinutes(40)));
    }

    private void visitaSvolta(Medico medico, Paziente paziente, LocalDateTime inizio, String motivo) {
        prenota(medico, paziente, inizio, motivo);
    }

    private void visitaFutura(Medico medico, Paziente paziente, LocalDateTime inizio, String motivo) {
        prenota(medico, paziente, inizio, motivo);
    }

    private void generaMisurazioniRossi(Paziente rossi, LocalDate oggi) {
        for (int giorniFa = 27; giorniFa >= 0; giorniFa--) {
            LocalDate giorno = oggi.minusDays(giorniFa);
            LocalDateTime mattina = giorno.atTime(7, 30);
            // La terapia fa scendere gradualmente la pressione, con qualche picco occasionale
            double effettoTerapia = (27 - giorniFa) * 0.45;
            double sistolica = 141 - effettoTerapia + rumore(6);
            double diastolica = 88 - effettoTerapia * 0.4 + rumore(4);
            if (giorniFa == 1) {
                sistolica = 152; // picco recente: genera un avviso non ancora letto
                diastolica = 95;
            }
            registra(rossi, TipoParametro.PRESSIONE_SISTOLICA, Math.round(sistolica), mattina, null);
            registra(rossi, TipoParametro.PRESSIONE_DIASTOLICA, Math.round(diastolica), mattina, null);
            registra(rossi, TipoParametro.FREQUENZA_CARDIACA, Math.round(74 + rumore(6)), mattina, null);
            if (giorniFa <= 13 && giorniFa % 2 == 0) {
                double glicemia = giorniFa == 0 ? 138 : 112 + rumore(14);
                registra(rossi, TipoParametro.GLICEMIA, Math.round(glicemia), giorno.atTime(7, 0),
                        giorniFa == 0 ? "Cena abbondante la sera prima" : null);
            }
            if (giorniFa % 7 == 0) {
                registra(rossi, TipoParametro.PESO, Math.round((86.0 - (27 - giorniFa) * 0.06) * 10) / 10.0,
                        giorno.atTime(7, 15), null);
            }
        }
    }

    private void generaMisurazioniBianchi(Paziente bianchi, LocalDate oggi) {
        for (int giorniFa = 10; giorniFa >= 0; giorniFa -= 2) {
            LocalDateTime sera = oggi.minusDays(giorniFa).atTime(21, 0);
            registra(bianchi, TipoParametro.FREQUENZA_CARDIACA, Math.round(78 + rumore(10)), sera,
                    giorniFa == 4 ? "Palpitazioni dopo il caffè" : null);
            registra(bianchi, TipoParametro.PRESSIONE_SISTOLICA, Math.round(118 + rumore(6)), sera, null);
            registra(bianchi, TipoParametro.PRESSIONE_DIASTOLICA, Math.round(76 + rumore(4)), sera, null);
        }
    }

    private void registra(Paziente paziente, TipoParametro tipo, double valore, LocalDateTime quando, String note) {
        // Se l'applicazione viene avviata prima dell'orario previsto, la misurazione di oggi è anticipata ad adesso
        LocalDateTime adesso = LocalDateTime.now(clock);
        LocalDateTime rilevataIl = quando.isAfter(adesso) ? adesso.minusMinutes(1) : quando;
        monitoraggio.registraMisurazione(paziente.getId(), new MisurazioneRequest(tipo, valore, rilevataIl, note));
    }

    private double rumore(double ampiezza) {
        return (casuale.nextDouble() * 2 - 1) * ampiezza;
    }

    private static boolean isFineSettimana(LocalDate giorno) {
        return giorno.getDayOfWeek() == DayOfWeek.SATURDAY || giorno.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    private static LocalDate giornoFeriale(LocalDate giorno) {
        LocalDate risultato = giorno;
        while (isFineSettimana(risultato)) {
            risultato = risultato.plusDays(1);
        }
        return risultato;
    }

    private static LocalDate giornoFerialePrecedente(LocalDate oggi) {
        LocalDate risultato = oggi.minusDays(1);
        while (isFineSettimana(risultato)) {
            risultato = risultato.minusDays(1);
        }
        return risultato;
    }
}

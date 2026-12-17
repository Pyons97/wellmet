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
import java.time.MonthDay;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Popola il database all'avvio con dati di fantasia di un centro medico polispecialistico, così l'applicazione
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
        Medico ferri = medici.save(new Medico("elena.ferri@centromedico.example", pwdMedici, "Dott.ssa", "Elena", "Ferri",
                cardiologia, "Cardiologa con esperienza ventennale nella gestione dell'ipertensione e dello scompenso cardiaco."));
        Medico bellini = medici.save(new Medico("marco.bellini@centromedico.example", pwdMedici, "Dott.", "Marco", "Bellini",
                diabetologia, "Diabetologo, si occupa di diabete di tipo 2 e di educazione terapeutica del paziente."));
        Medico santoro = medici.save(new Medico("giulia.santoro@centromedico.example", pwdMedici, "Dott.ssa", "Giulia", "Santoro",
                dermatologia, "Dermatologa, esperta in dermatoscopia digitale e prevenzione del melanoma."));
        Medico moretti = medici.save(new Medico("luca.moretti@centromedico.example", pwdMedici, "Dott.", "Luca", "Moretti",
                medicinaGenerale, "Medico internista, segue check-up e percorsi di prevenzione."));
        Medico gallo = medici.save(new Medico("andrea.gallo@centromedico.example", pwdMedici, "Dott.", "Andrea", "Gallo",
                ortopedia, "Ortopedico, specializzato in traumatologia sportiva e patologie della colonna."));

        // --- Gli altri medici del centro: ogni specialità ha almeno due medici, con orari complementari
        aggiungiMedici(cardiologia, 30, pwdMedici, oggi,
                new Collega("Dott.", "Stefano", "Conti", "Cardiologo, esperto in ecocardiografia e prevenzione cardiovascolare."),
                new Collega("Dott.ssa", "Valeria", "Marino", "Cardiologa, segue le aritmie e i controlli con Holter ed elettrocardiogramma."));
        aggiungiMedici(diabetologia, 30, pwdMedici, oggi,
                new Collega("Dott.ssa", "Laura", "Fontana", "Diabetologa, segue il diabete in gravidanza e i microinfusori di insulina."));
        aggiungiMedici(dermatologia, 20, pwdMedici, oggi,
                new Collega("Dott.", "Riccardo", "Greco", "Dermatologo, si occupa di psoriasi, acne e dermatiti."));
        aggiungiMedici(medicinaGenerale, 20, pwdMedici, oggi,
                new Collega("Dott.ssa", "Francesca", "Ricci", "Medico di medicina generale, segue prevenzione e malattie croniche."),
                new Collega("Dott.", "Alberto", "Colombo", "Medico di medicina generale, si occupa di check-up e certificazioni."));
        aggiungiMedici(ortopedia, 30, pwdMedici, oggi,
                new Collega("Dott.ssa", "Silvia", "Barbieri", "Specialista in ortopedia, esperta in patologie della spalla e del ginocchio."));
        aggiungiMedici(specialita("Allergologia", "Allergie respiratorie, alimentari e cutanee, test allergologici"), 30, pwdMedici, oggi,
                new Collega("Dott.ssa", "Marta", "Esposito", "Allergologa, esegue test cutanei e segue asma allergico e allergie alimentari."),
                new Collega("Dott.", "Davide", "Romano", "Allergologo, si occupa di immunoterapia specifica e allergie ai farmaci."));
        aggiungiMedici(specialita("Angiologia", "Malattie di arterie, vene e vasi linfatici, ecocolordoppler"), 30, pwdMedici, oggi,
                new Collega("Dott.", "Giorgio", "Lombardi", "Angiologo, esegue ecocolordoppler e segue l'insufficienza venosa."),
                new Collega("Dott.ssa", "Elisa", "Mancini", "Angiologa, si occupa di arteriopatie e prevenzione della trombosi."));
        aggiungiMedici(specialita("Chirurgia generale", "Visite chirurgiche e piccoli interventi in ambulatorio"), 30, pwdMedici, oggi,
                new Collega("Dott.", "Fabio", "Rinaldi", "Chirurgo generale, valuta ernie e cisti ed esegue piccoli interventi ambulatoriali."),
                new Collega("Dott.ssa", "Cristina", "Caruso", "Chirurga, si occupa di chirurgia della parete addominale e proctologia."));
        aggiungiMedici(specialita("Chirurgia plastica", "Chirurgia ricostruttiva ed estetica, cicatrici e lesioni della pelle"), 30, pwdMedici, oggi,
                new Collega("Dott.", "Lorenzo", "Mariani", "Chirurgo plastico, si occupa di chirurgia ricostruttiva e trattamento delle cicatrici."),
                new Collega("Dott.ssa", "Irene", "Costa", "Chirurga plastica, esperta nell'asportazione di lesioni cutanee."));
        aggiungiMedici(specialita("Ematologia", "Anemie, disturbi della coagulazione e malattie del sangue"), 30, pwdMedici, oggi,
                new Collega("Dott.ssa", "Sara", "Giordano", "Ematologa, segue anemie e disturbi della coagulazione."),
                new Collega("Dott.", "Massimo", "Rizzo", "Ematologo, si occupa di terapia anticoagulante e malattie del sangue."));
        aggiungiMedici(specialita("Endocrinologia", "Tiroide, ormoni e malattie delle ghiandole endocrine"), 30, pwdMedici, oggi,
                new Collega("Dott.ssa", "Paola", "De Luca", "Endocrinologa, esperta in malattie della tiroide ed ecografia tiroidea."),
                new Collega("Dott.", "Simone", "Ferrara", "Endocrinologo, segue osteoporosi e disturbi ormonali."));
        aggiungiMedici(specialita("Fisiatria", "Riabilitazione dopo traumi, interventi e malattie neurologiche"), 30, pwdMedici, oggi,
                new Collega("Dott.", "Nicola", "Martini", "Fisiatra, imposta i percorsi di riabilitazione dopo traumi e interventi."),
                new Collega("Dott.ssa", "Federica", "Leone", "Fisiatra, si occupa di riabilitazione neurologica e del dolore cronico."));
        aggiungiMedici(specialita("Gastroenterologia", "Disturbi di stomaco, intestino, fegato e pancreas"), 30, pwdMedici, oggi,
                new Collega("Dott.", "Antonio", "Longo", "Gastroenterologo, segue reflusso, colon irritabile e malattie infiammatorie intestinali."),
                new Collega("Dott.ssa", "Roberta", "Gentile", "Gastroenterologa, esperta in malattie del fegato e celiachia."));
        aggiungiMedici(specialita("Geriatria", "Salute, memoria e autonomia della persona anziana"), 45, pwdMedici, oggi,
                new Collega("Dott.", "Franco", "Vitale", "Geriatra, valuta memoria, equilibrio e autonomia della persona anziana."),
                new Collega("Dott.ssa", "Gabriella", "Martinelli", "Geriatra, segue i pazienti anziani con più malattie croniche."));
        aggiungiMedici(specialita("Ginecologia e ostetricia", "Salute della donna, prevenzione e controlli in gravidanza"), 30, pwdMedici, oggi,
                new Collega("Dott.ssa", "Claudia", "Serra", "Ginecologa, segue la gravidanza e la prevenzione dei tumori femminili."),
                new Collega("Dott.", "Enrico", "Coppola", "Ginecologo, esperto in ecografia ostetrica e menopausa."));
        aggiungiMedici(specialita("Malattie infettive", "Infezioni, vaccinazioni e medicina dei viaggi"), 30, pwdMedici, oggi,
                new Collega("Dott.", "Roberto", "De Santis", "Infettivologo, si occupa di vaccinazioni e medicina dei viaggi."),
                new Collega("Dott.ssa", "Monica", "D'Angelo", "Infettivologa, segue infezioni ricorrenti e terapie antibiotiche."));
        aggiungiMedici(specialita("Medicina del lavoro", "Visite di idoneità e sorveglianza sanitaria dei lavoratori"), 20, pwdMedici, oggi,
                new Collega("Dott.", "Claudio", "Marchetti", "Medico del lavoro, esegue visite di idoneità e sorveglianza sanitaria."),
                new Collega("Dott.ssa", "Daniela", "Parisi", "Medico del lavoro, si occupa di rischi professionali e stress lavoro-correlato."));
        aggiungiMedici(specialita("Medicina dello sport", "Certificati di idoneità sportiva e prevenzione degli infortuni"), 30, pwdMedici, oggi,
                new Collega("Dott.", "Alessandro", "Villa", "Medico dello sport, rilascia certificati di idoneità agonistica con test da sforzo."),
                new Collega("Dott.ssa", "Beatrice", "Conte", "Medico dello sport, segue la prevenzione degli infortuni negli sportivi."));
        aggiungiMedici(specialita("Nefrologia", "Malattie dei reni, calcoli e ipertensione di origine renale"), 30, pwdMedici, oggi,
                new Collega("Dott.", "Vincenzo", "Ferraro", "Nefrologo, segue l'insufficienza renale cronica e i calcoli renali."),
                new Collega("Dott.ssa", "Teresa", "Fabbri", "Nefrologa, si occupa di ipertensione di origine renale."));
        aggiungiMedici(specialita("Neurologia", "Cefalee, epilessia, disturbi del movimento e della memoria"), 30, pwdMedici, oggi,
                new Collega("Dott.ssa", "Alessia", "Grasso", "Neurologa, segue cefalee ed epilessia."),
                new Collega("Dott.", "Michele", "Valentini", "Neurologo, esperto in malattia di Parkinson e disturbi della memoria."));
        aggiungiMedici(specialita("Neuropsichiatria infantile", "Sviluppo, apprendimento e comportamento di bambini e ragazzi"), 45, pwdMedici, oggi,
                new Collega("Dott.ssa", "Veronica", "Messina", "Neuropsichiatra infantile, segue disturbi dell'apprendimento e dell'attenzione."),
                new Collega("Dott.", "Giacomo", "Sala", "Neuropsichiatra infantile, si occupa di sviluppo del linguaggio e autismo."));
        aggiungiMedici(specialita("Nutrizione clinica", "Piani alimentari per sovrappeso, malattie metaboliche e intolleranze"), 45, pwdMedici, oggi,
                new Collega("Dott.ssa", "Serena", "Barone", "Medico nutrizionista, imposta piani alimentari per sovrappeso e malattie metaboliche."),
                new Collega("Dott.", "Gianluca", "Guerra", "Medico nutrizionista, segue l'alimentazione nello sport e nelle intolleranze."));
        aggiungiMedici(specialita("Oculistica", "Controllo della vista e malattie dell'occhio"), 20, pwdMedici, oggi,
                new Collega("Dott.", "Pietro", "De Angelis", "Oculista, esegue visite della vista e controlli per glaucoma e cataratta."),
                new Collega("Dott.ssa", "Ilaria", "Gatti", "Oculista, si occupa di oculistica pediatrica e malattie della retina."));
        aggiungiMedici(specialita("Oncologia", "Prevenzione, diagnosi precoce e controlli dopo le terapie"), 45, pwdMedici, oggi,
                new Collega("Dott.ssa", "Raffaella", "Pellegrini", "Oncologa, segue la prevenzione e i controlli dopo le terapie."),
                new Collega("Dott.", "Carlo", "Palumbo", "Oncologo, si occupa di diagnosi precoce e consulenze sui fattori di rischio."));
        aggiungiMedici(specialita("Otorinolaringoiatria", "Orecchio, naso e gola, disturbi dell'udito e dell'equilibrio"), 20, pwdMedici, oggi,
                new Collega("Dott.", "Emanuele", "Sanna", "Otorinolaringoiatra, segue sinusiti, disturbi dell'udito e vertigini."),
                new Collega("Dott.ssa", "Barbara", "Farina", "Otorinolaringoiatra, esperta in esame dell'udito e disturbi della voce."));
        aggiungiMedici(specialita("Pediatria", "Salute e crescita di neonati, bambini e adolescenti"), 20, pwdMedici, oggi,
                new Collega("Dott.ssa", "Chiara", "Rizzi", "Pediatra, segue la crescita e le vaccinazioni dei bambini."),
                new Collega("Dott.", "Filippo", "Monti", "Pediatra, si occupa di allergie e problemi respiratori in età pediatrica."));
        aggiungiMedici(specialita("Pneumologia", "Asma, BPCO e malattie dell'apparato respiratorio"), 30, pwdMedici, oggi,
                new Collega("Dott.", "Mauro", "Cattaneo", "Pneumologo, esegue spirometrie e segue asma e BPCO."),
                new Collega("Dott.ssa", "Lucia", "Morelli", "Pneumologa, si occupa di apnee notturne e disturbi respiratori del sonno."));
        aggiungiMedici(specialita("Psichiatria", "Ansia, depressione, disturbi dell'umore e del sonno"), 45, pwdMedici, oggi,
                new Collega("Dott.ssa", "Valentina", "Amato", "Psichiatra, si occupa di disturbi d'ansia e dell'umore."),
                new Collega("Dott.", "Tommaso", "Silvestri", "Psichiatra, segue i disturbi del sonno e i periodi di forte stress."));
        aggiungiMedici(specialita("Reumatologia", "Artrite, artrosi e malattie autoimmuni delle articolazioni"), 30, pwdMedici, oggi,
                new Collega("Dott.ssa", "Giovanna", "Mazza", "Reumatologa, segue artrite reumatoide e malattie autoimmuni."),
                new Collega("Dott.", "Daniele", "Testa", "Reumatologo, si occupa di artrosi, gotta e fibromialgia."));
        aggiungiMedici(specialita("Urologia", "Apparato urinario, prostata e salute maschile"), 30, pwdMedici, oggi,
                new Collega("Dott.", "Luigi", "Carbone", "Urologo, segue la prostata e i disturbi urinari."),
                new Collega("Dott.ssa", "Erica", "Benedetti", "Urologa, si occupa di incontinenza e infezioni urinarie."));

        // --- Pazienti
        String pwdPazienti = passwordEncoder.encode(PASSWORD_PAZIENTI);
        Paziente rossi = pazienti.save(new Paziente("mario.rossi@example.com", pwdPazienti, "Mario", "Rossi",
                "RSSMRA62C15H501Z", LocalDate.of(1962, 3, 15), "+39 333 1234567"));
        Paziente bianchi = pazienti.save(new Paziente("anna.bianchi@example.com", pwdPazienti, "Anna", "Bianchi",
                "BNCNNA85M52F205K", LocalDate.of(1985, 8, 12), "+39 347 7654321"));
        Paziente verdi = pazienti.save(new Paziente("paolo.verdi@example.com", pwdPazienti, "Paolo", "Verdi",
                "VRDPLA78T10L219Q", LocalDate.of(1978, 12, 10), null));

        // --- Disponibilità future (prossime due settimane, giorni feriali non festivi)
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

    /** Medico del catalogo senza storico dimostrativo: nome, presentazione e, in base all'ordine, il turno. */
    private record Collega(String titolo, String nome, String cognome, String presentazione) {}

    /** Turni di ambulatorio assegnati a rotazione ai medici della stessa specialità, così gli orari si completano. */
    private static final List<Turno> TURNI = List.of(
            new Turno(EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY), LocalTime.of(9, 0), LocalTime.of(13, 0)),
            new Turno(EnumSet.of(DayOfWeek.TUESDAY, DayOfWeek.THURSDAY), LocalTime.of(14, 30), LocalTime.of(18, 30)),
            new Turno(EnumSet.of(DayOfWeek.TUESDAY, DayOfWeek.THURSDAY), LocalTime.of(9, 0), LocalTime.of(13, 0)));

    private record Turno(Set<DayOfWeek> giorni, LocalTime dalle, LocalTime alle) {}

    private Specializzazione specialita(String nome, String descrizione) {
        return specializzazioni.save(new Specializzazione(nome, descrizione));
    }

    private void aggiungiMedici(Specializzazione specialita, int minutiVisita, String password, LocalDate oggi,
                                Collega... colleghi) {
        for (int i = 0; i < colleghi.length; i++) {
            Collega c = colleghi[i];
            Medico medico = medici.save(new Medico(email(c.nome(), c.cognome()), password, c.titolo(), c.nome(),
                    c.cognome(), specialita, c.presentazione()));
            Turno turno = TURNI.get(i % TURNI.size());
            generaDisponibilita(medico, oggi, turno.giorni(), turno.dalle(), turno.alle(), minutiVisita);
        }
    }

    /** nome.cognome@centromedico.example, senza accenti, spazi e apostrofi (es. paola.deluca@centromedico.example). */
    private static String email(String nome, String cognome) {
        String senzaAccenti = Normalizer.normalize(nome + "." + cognome, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return senzaAccenti.toLowerCase(Locale.ROOT).replaceAll("[^a-z.]", "") + "@centromedico.example";
    }

    private void generaDisponibilita(Medico medico, LocalDate dal, LocalTime oraInizio, LocalTime oraFine, int minuti) {
        generaDisponibilita(medico, dal, EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), oraInizio, oraFine, minuti);
    }

    private void generaDisponibilita(Medico medico, LocalDate dal, Set<DayOfWeek> giorni, LocalTime oraInizio,
                                     LocalTime oraFine, int minuti) {
        List<FasciaOraria> nuove = new ArrayList<>();
        for (LocalDate giorno = dal; giorno.isBefore(dal.plusDays(15)); giorno = giorno.plusDays(1)) {
            if (!giorni.contains(giorno.getDayOfWeek()) || isFestivo(giorno)) {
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

    /** Festività nazionali a data fissa, in cui il centro è chiuso. */
    private static final Set<MonthDay> FESTIVITA_FISSE = Set.of(
            MonthDay.of(1, 1), MonthDay.of(1, 6), MonthDay.of(4, 25), MonthDay.of(5, 1), MonthDay.of(6, 2),
            MonthDay.of(8, 15), MonthDay.of(11, 1), MonthDay.of(12, 8), MonthDay.of(12, 25), MonthDay.of(12, 26));

    private static boolean isFestivo(LocalDate giorno) {
        return FESTIVITA_FISSE.contains(MonthDay.from(giorno)) || giorno.equals(pasqua(giorno.getYear()).plusDays(1));
    }

    /** Domenica di Pasqua nel calendario gregoriano (algoritmo di Meeus/Jones/Butcher): serve per il lunedì dell'Angelo. */
    private static LocalDate pasqua(int anno) {
        int a = anno % 19, b = anno / 100, c = anno % 100, d = b / 4, e = b % 4;
        int f = (b + 8) / 25, g = (b - f + 1) / 3, h = (19 * a + b - d - g + 15) % 30;
        int i = c / 4, k = c % 4, l = (32 + 2 * e + 2 * i - h - k) % 7, m = (a + 11 * h + 22 * l) / 451;
        int mese = (h + l - 7 * m + 114) / 31, giorno = (h + l - 7 * m + 114) % 31 + 1;
        return LocalDate.of(anno, mese, giorno);
    }

    /** Giorni in cui il centro è chiuso: fine settimana e festività. */
    private static boolean isChiuso(LocalDate giorno) {
        return giorno.getDayOfWeek() == DayOfWeek.SATURDAY || giorno.getDayOfWeek() == DayOfWeek.SUNDAY
                || isFestivo(giorno);
    }

    private static LocalDate giornoFeriale(LocalDate giorno) {
        LocalDate risultato = giorno;
        while (isChiuso(risultato)) {
            risultato = risultato.plusDays(1);
        }
        return risultato;
    }

    private static LocalDate giornoFerialePrecedente(LocalDate oggi) {
        LocalDate risultato = oggi.minusDays(1);
        while (isChiuso(risultato)) {
            risultato = risultato.minusDays(1);
        }
        return risultato;
    }
}

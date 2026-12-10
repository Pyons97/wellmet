package it.wellmet.domain;

import it.wellmet.exception.OperazioneNonConsentitaException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Visita prenotata da un paziente in una fascia oraria di un medico.
 * L'entità protegge il proprio ciclo di vita: lo stato cambia solo attraverso
 * i metodi {@link #annulla} e {@link #completa}, che verificano le regole di business.
 */
@Entity
@Table(name = "appuntamenti")
public class Appuntamento {

    /** Un appuntamento può essere annullato dal paziente fino a 24 ore prima della visita. */
    public static final Duration PREAVVISO_MINIMO_ANNULLAMENTO = Duration.ofHours(24);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "paziente_id")
    private Paziente paziente;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "fascia_id")
    private FasciaOraria fascia;

    @Column(length = 300)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatoAppuntamento stato;

    @Column(name = "creato_il", nullable = false)
    private LocalDateTime creatoIl;

    @OneToOne(mappedBy = "appuntamento", fetch = FetchType.LAZY)
    private Referto referto;

    protected Appuntamento() {
        // richiesto da JPA
    }

    public Appuntamento(Paziente paziente, FasciaOraria fascia, String motivo, LocalDateTime adesso) {
        fascia.prenota(adesso);
        this.paziente = paziente;
        this.fascia = fascia;
        this.motivo = motivo;
        this.stato = StatoAppuntamento.PRENOTATO;
        this.creatoIl = adesso;
    }

    public boolean isAnnullabile(LocalDateTime adesso) {
        return stato == StatoAppuntamento.PRENOTATO
                && !adesso.plus(PREAVVISO_MINIMO_ANNULLAMENTO).isAfter(fascia.getInizio());
    }

    public void annulla(LocalDateTime adesso) {
        if (stato != StatoAppuntamento.PRENOTATO) {
            throw new OperazioneNonConsentitaException("Solo un appuntamento prenotato può essere annullato");
        }
        if (!isAnnullabile(adesso)) {
            throw new OperazioneNonConsentitaException(
                    "Gli appuntamenti possono essere annullati online fino a 24 ore prima della visita: "
                            + "per annullamenti tardivi contatta la segreteria del centro");
        }
        stato = StatoAppuntamento.ANNULLATO;
        fascia.libera();
    }

    /** Chiude la visita emettendo il referto. Restituisce il referto creato, da salvare a cura del servizio. */
    public Referto completa(String diagnosi, String terapia, String note, LocalDateTime adesso) {
        if (stato != StatoAppuntamento.PRENOTATO) {
            throw new OperazioneNonConsentitaException("Il referto può essere emesso solo per una visita prenotata e non ancora refertata");
        }
        if (fascia.getInizio().isAfter(adesso)) {
            throw new OperazioneNonConsentitaException("Non è possibile refertare una visita che non è ancora iniziata");
        }
        this.referto = new Referto(this, diagnosi, terapia, note, adesso);
        this.stato = StatoAppuntamento.COMPLETATO;
        return referto;
    }

    public Medico getMedico() {
        return fascia.getMedico();
    }

    public Long getId() {
        return id;
    }

    public Paziente getPaziente() {
        return paziente;
    }

    public FasciaOraria getFascia() {
        return fascia;
    }

    public String getMotivo() {
        return motivo;
    }

    public StatoAppuntamento getStato() {
        return stato;
    }

    public LocalDateTime getCreatoIl() {
        return creatoIl;
    }

    public Referto getReferto() {
        return referto;
    }
}

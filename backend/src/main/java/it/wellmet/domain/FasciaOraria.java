package it.wellmet.domain;

import it.wellmet.exception.OperazioneNonConsentitaException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDateTime;

/**
 * Intervallo di tempo in cui un medico è disponibile per una visita.
 * Il campo {@code versione} abilita il locking ottimistico: se due pazienti tentano di prenotare
 * la stessa fascia nello stesso istante, solo il primo salvataggio va a buon fine.
 */
@Entity
@Table(name = "fasce_orarie", indexes = @Index(name = "idx_fascia_medico_inizio", columnList = "medico_id, inizio"))
public class FasciaOraria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "medico_id")
    private Medico medico;

    @Column(nullable = false)
    private LocalDateTime inizio;

    @Column(nullable = false)
    private LocalDateTime fine;

    @Column(nullable = false)
    private boolean prenotata;

    @Version
    private Long versione;

    protected FasciaOraria() {
        // richiesto da JPA
    }

    public FasciaOraria(Medico medico, LocalDateTime inizio, LocalDateTime fine) {
        if (!fine.isAfter(inizio)) {
            throw new IllegalArgumentException("La fine della fascia deve essere successiva all'inizio");
        }
        this.medico = medico;
        this.inizio = inizio;
        this.fine = fine;
    }

    /** Occupa la fascia. Le regole sono incapsulate qui, così nessun servizio può aggirarle. */
    public void prenota(LocalDateTime adesso) {
        if (prenotata) {
            throw new OperazioneNonConsentitaException("La fascia oraria selezionata è già stata prenotata");
        }
        if (!inizio.isAfter(adesso)) {
            throw new OperazioneNonConsentitaException("Non è possibile prenotare una fascia oraria già passata");
        }
        prenotata = true;
    }

    /** Rende di nuovo disponibile la fascia (ad esempio dopo un annullamento). */
    public void libera() {
        prenotata = false;
    }

    public Long getId() {
        return id;
    }

    public Medico getMedico() {
        return medico;
    }

    public LocalDateTime getInizio() {
        return inizio;
    }

    public LocalDateTime getFine() {
        return fine;
    }

    public boolean isPrenotata() {
        return prenotata;
    }
}

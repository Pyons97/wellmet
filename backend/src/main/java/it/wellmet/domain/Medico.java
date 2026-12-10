package it.wellmet.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Medico specialista del centro: gestisce agenda, referti e monitoraggio dei pazienti. */
@Entity
@Table(name = "medici")
public class Medico extends Utente {

    @Column(nullable = false, length = 10)
    private String titolo;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "specializzazione_id")
    private Specializzazione specializzazione;

    @Column(length = 500)
    private String presentazione;

    protected Medico() {
        // richiesto da JPA
    }

    public Medico(String email, String passwordHash, String titolo, String nome, String cognome,
                  Specializzazione specializzazione, String presentazione) {
        super(email, passwordHash, nome, cognome);
        this.titolo = titolo;
        this.specializzazione = specializzazione;
        this.presentazione = presentazione;
    }

    @Override
    public Ruolo getRuolo() {
        return Ruolo.MEDICO;
    }

    /** Ridefinizione (override): per i medici il nome mostrato include il titolo, es. "Dott.ssa Elena Ferri". */
    @Override
    public String getNomeCompleto() {
        return titolo + " " + super.getNomeCompleto();
    }

    public String getTitolo() {
        return titolo;
    }

    public Specializzazione getSpecializzazione() {
        return specializzazione;
    }

    public String getPresentazione() {
        return presentazione;
    }
}

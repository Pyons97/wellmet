package it.wellmet.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.Period;

/** Paziente del centro medico: prenota visite, consulta referti e registra i propri parametri. */
@Entity
@Table(name = "pazienti")
public class Paziente extends Utente {

    @Column(name = "codice_fiscale", nullable = false, unique = true, length = 16)
    private String codiceFiscale;

    @Column(name = "data_nascita", nullable = false)
    private LocalDate dataNascita;

    @Column(length = 20)
    private String telefono;

    protected Paziente() {
        // richiesto da JPA
    }

    public Paziente(String email, String passwordHash, String nome, String cognome,
                    String codiceFiscale, LocalDate dataNascita, String telefono) {
        super(email, passwordHash, nome, cognome);
        this.codiceFiscale = codiceFiscale.trim().toUpperCase();
        this.dataNascita = dataNascita;
        this.telefono = telefono;
    }

    @Override
    public Ruolo getRuolo() {
        return Ruolo.PAZIENTE;
    }

    public int getEta(LocalDate oggi) {
        return Period.between(dataNascita, oggi).getYears();
    }

    public String getCodiceFiscale() {
        return codiceFiscale;
    }

    public LocalDate getDataNascita() {
        return dataNascita;
    }

    public String getTelefono() {
        return telefono;
    }
}

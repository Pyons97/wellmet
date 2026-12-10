package it.wellmet.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * Utente generico della piattaforma. È astratta: nel sistema esistono solo pazienti e medici,
 * che ereditano i dati comuni (credenziali e anagrafica) e definiscono il proprio ruolo.
 * La strategia JOINED produce una tabella "utenti" più una tabella per ciascuna sottoclasse.
 */
@Entity
@Table(name = "utenti")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Utente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 60)
    private String nome;

    @Column(nullable = false, length = 60)
    private String cognome;

    protected Utente() {
        // richiesto da JPA
    }

    protected Utente(String email, String passwordHash, String nome, String cognome) {
        this.email = email.trim().toLowerCase();
        this.passwordHash = passwordHash;
        this.nome = nome.trim();
        this.cognome = cognome.trim();
    }

    /** Ogni sottoclasse dichiara il proprio ruolo, usato per le autorizzazioni. */
    public abstract Ruolo getRuolo();

    /** Nome da mostrare nell'interfaccia; i medici lo ridefiniscono aggiungendo il titolo. */
    public String getNomeCompleto() {
        return nome + " " + cognome;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getNome() {
        return nome;
    }

    public String getCognome() {
        return cognome;
    }
}

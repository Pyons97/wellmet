package it.wellmet.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Esito di una visita, scritto dal medico e consultabile dal paziente. */
@Entity
@Table(name = "referti")
public class Referto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "appuntamento_id", unique = true)
    private Appuntamento appuntamento;

    @Column(nullable = false, length = 2000)
    private String diagnosi;

    @Column(length = 2000)
    private String terapia;

    @Column(length = 2000)
    private String note;

    @Column(name = "emesso_il", nullable = false)
    private LocalDateTime emessoIl;

    protected Referto() {
        // richiesto da JPA
    }

    Referto(Appuntamento appuntamento, String diagnosi, String terapia, String note, LocalDateTime emessoIl) {
        this.appuntamento = appuntamento;
        this.diagnosi = diagnosi;
        this.terapia = terapia;
        this.note = note;
        this.emessoIl = emessoIl;
    }

    public Long getId() {
        return id;
    }

    public Appuntamento getAppuntamento() {
        return appuntamento;
    }

    public String getDiagnosi() {
        return diagnosi;
    }

    public String getTerapia() {
        return terapia;
    }

    public String getNote() {
        return note;
    }

    public LocalDateTime getEmessoIl() {
        return emessoIl;
    }
}

package it.wellmet.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Valore di un parametro di salute registrato dal paziente nel proprio diario. */
@Entity
@Table(name = "misurazioni", indexes = @Index(name = "idx_misurazione_paziente_tipo", columnList = "paziente_id, tipo, rilevata_il"))
public class Misurazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "paziente_id")
    private Paziente paziente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoParametro tipo;

    @Column(nullable = false)
    private double valore;

    @Column(name = "rilevata_il", nullable = false)
    private LocalDateTime rilevataIl;

    @Column(length = 300)
    private String note;

    @Column(name = "fuori_soglia", nullable = false)
    private boolean fuoriSoglia;

    protected Misurazione() {
        // richiesto da JPA
    }

    public Misurazione(Paziente paziente, TipoParametro tipo, double valore, LocalDateTime rilevataIl, String note) {
        this.paziente = paziente;
        this.tipo = tipo;
        this.valore = valore;
        this.rilevataIl = rilevataIl;
        this.note = note;
    }

    public void segnalaFuoriSoglia() {
        this.fuoriSoglia = true;
    }

    public Long getId() {
        return id;
    }

    public Paziente getPaziente() {
        return paziente;
    }

    public TipoParametro getTipo() {
        return tipo;
    }

    public double getValore() {
        return valore;
    }

    public LocalDateTime getRilevataIl() {
        return rilevataIl;
    }

    public String getNote() {
        return note;
    }

    public boolean isFuoriSoglia() {
        return fuoriSoglia;
    }
}

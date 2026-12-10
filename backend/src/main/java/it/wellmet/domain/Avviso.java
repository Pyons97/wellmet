package it.wellmet.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Segnalazione per il medico: una misurazione di un suo paziente ha superato una soglia impostata. */
@Entity
@Table(name = "avvisi")
public class Avviso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "misurazione_id")
    private Misurazione misurazione;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "soglia_id")
    private SogliaAllerta soglia;

    @Column(nullable = false, length = 300)
    private String messaggio;

    @Column(nullable = false)
    private boolean letto;

    @Column(name = "creato_il", nullable = false)
    private LocalDateTime creatoIl;

    protected Avviso() {
        // richiesto da JPA
    }

    public Avviso(Misurazione misurazione, SogliaAllerta soglia, String messaggio, LocalDateTime creatoIl) {
        this.misurazione = misurazione;
        this.soglia = soglia;
        this.messaggio = messaggio;
        this.creatoIl = creatoIl;
    }

    public void segnaComeLetto() {
        this.letto = true;
    }

    public Long getId() {
        return id;
    }

    public Misurazione getMisurazione() {
        return misurazione;
    }

    public SogliaAllerta getSoglia() {
        return soglia;
    }

    public String getMessaggio() {
        return messaggio;
    }

    public boolean isLetto() {
        return letto;
    }

    public LocalDateTime getCreatoIl() {
        return creatoIl;
    }
}

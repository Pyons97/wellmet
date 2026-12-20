package it.wellmet.domain;

import it.wellmet.exception.DatiNonValidiException;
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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.Optional;

/**
 * Intervallo di valori considerato accettabile da un medico per un parametro di un suo paziente.
 * Quando una misurazione esce dall'intervallo viene generato un avviso per il medico.
 */
@Entity
@Table(name = "soglie_allerta",
        uniqueConstraints = @UniqueConstraint(name = "uk_soglia", columnNames = {"medico_id", "paziente_id", "tipo"}))
public class SogliaAllerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "medico_id")
    private Medico medico;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "paziente_id")
    private Paziente paziente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoParametro tipo;

    private Double minimo;

    private Double massimo;

    protected SogliaAllerta() {
        // richiesto da JPA
    }

    public SogliaAllerta(Medico medico, Paziente paziente, TipoParametro tipo, Double minimo, Double massimo) {
        this.medico = medico;
        this.paziente = paziente;
        this.tipo = tipo;
        aggiorna(minimo, massimo);
    }

    public final void aggiorna(Double nuovoMinimo, Double nuovoMassimo) {
        if (nuovoMinimo == null && nuovoMassimo == null) {
            throw new DatiNonValidiException("Indicare almeno un limite (minimo o massimo) per " + tipo.getEtichetta());
        }
        if (nonNumerico(nuovoMinimo) || nonNumerico(nuovoMassimo)) {
            throw new DatiNonValidiException("I limiti di " + tipo.getEtichetta() + " devono essere numeri validi");
        }
        if (nuovoMinimo != null && nuovoMassimo != null && nuovoMinimo >= nuovoMassimo) {
            throw new DatiNonValidiException("Per " + tipo.getEtichetta() + " il minimo deve essere inferiore al massimo");
        }
        this.minimo = nuovoMinimo;
        this.massimo = nuovoMassimo;
    }

    /**
     * Verifica un valore rispetto alla soglia.
     *
     * @return un messaggio che descrive il superamento, oppure vuoto se il valore è nella norma
     */
    public Optional<String> verifica(double valore) {
        if (massimo != null && valore > massimo) {
            return Optional.of(String.format("%s: %s %s, sopra il limite massimo di %s %s",
                    tipo.getEtichetta(), formatta(valore), tipo.getUnita(), formatta(massimo), tipo.getUnita()));
        }
        if (minimo != null && valore < minimo) {
            return Optional.of(String.format("%s: %s %s, sotto il limite minimo di %s %s",
                    tipo.getEtichetta(), formatta(valore), tipo.getUnita(), formatta(minimo), tipo.getUnita()));
        }
        return Optional.empty();
    }

    private static boolean nonNumerico(Double valore) {
        return valore != null && !Double.isFinite(valore);
    }

    private static String formatta(double numero) {
        return numero == Math.rint(numero) ? String.valueOf((long) numero) : String.valueOf(numero);
    }

    public Long getId() {
        return id;
    }

    public Medico getMedico() {
        return medico;
    }

    public Paziente getPaziente() {
        return paziente;
    }

    public TipoParametro getTipo() {
        return tipo;
    }

    public Double getMinimo() {
        return minimo;
    }

    public Double getMassimo() {
        return massimo;
    }
}

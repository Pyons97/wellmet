package it.wellmet.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import it.wellmet.exception.DatiNonValidiException;
import it.wellmet.exception.OperazioneNonConsentitaException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Test unitari delle regole di business incapsulate nelle entità (senza database né Spring). */
class RegoleDominioTest {

    private static final LocalDateTime ADESSO = LocalDateTime.of(2026, 12, 10, 10, 0);

    private Medico medico;
    private Paziente paziente;

    @BeforeEach
    void preparaDati() {
        Specializzazione cardiologia = new Specializzazione("Cardiologia", "Cuore");
        medico = new Medico("medico@test.it", "hash", "Dott.ssa", "Elena", "Ferri", cardiologia, null);
        paziente = new Paziente("paziente@test.it", "hash", "Mario", "Rossi", "RSSMRA62C15H501Z",
                LocalDate.of(1962, 3, 15), null);
    }

    private FasciaOraria fasciaTra(int giorni) {
        LocalDateTime inizio = ADESSO.plusDays(giorni);
        return new FasciaOraria(medico, inizio, inizio.plusMinutes(30));
    }

    @Test
    @DisplayName("Il nome del medico include il titolo (override di getNomeCompleto)")
    void nomeMedicoConTitolo() {
        assertThat(medico.getNomeCompleto()).isEqualTo("Dott.ssa Elena Ferri");
        assertThat(paziente.getNomeCompleto()).isEqualTo("Mario Rossi");
    }

    @Test
    @DisplayName("Una fascia già prenotata non può essere prenotata una seconda volta")
    void fasciaGiaPrenotata() {
        FasciaOraria fascia = fasciaTra(3);
        new Appuntamento(paziente, fascia, "Controllo", ADESSO);

        assertThat(fascia.isPrenotata()).isTrue();
        assertThatThrownBy(() -> new Appuntamento(paziente, fascia, "Controllo", ADESSO))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("già stata prenotata");
    }

    @Test
    @DisplayName("Non si può prenotare una fascia nel passato")
    void fasciaPassata() {
        FasciaOraria fascia = fasciaTra(-1);
        assertThatThrownBy(() -> new Appuntamento(paziente, fascia, null, ADESSO))
                .isInstanceOf(OperazioneNonConsentitaException.class);
    }

    @Test
    @DisplayName("L'annullamento libera la fascia se fatto con almeno 24 ore di anticipo")
    void annullamentoInTempo() {
        FasciaOraria fascia = fasciaTra(2);
        Appuntamento appuntamento = new Appuntamento(paziente, fascia, null, ADESSO);

        appuntamento.annulla(ADESSO);

        assertThat(appuntamento.getStato()).isEqualTo(StatoAppuntamento.ANNULLATO);
        assertThat(fascia.isPrenotata()).isFalse();
    }

    @Test
    @DisplayName("L'annullamento a meno di 24 ore dalla visita è rifiutato")
    void annullamentoTardivo() {
        LocalDateTime inizio = ADESSO.plusHours(5);
        FasciaOraria fascia = new FasciaOraria(medico, inizio, inizio.plusMinutes(30));
        Appuntamento appuntamento = new Appuntamento(paziente, fascia, null, ADESSO);

        assertThat(appuntamento.isAnnullabile(ADESSO)).isFalse();
        assertThatThrownBy(() -> appuntamento.annulla(ADESSO))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("24 ore");
        assertThat(fascia.isPrenotata()).isTrue();
    }

    @Test
    @DisplayName("Il referto si emette solo dopo l'inizio della visita e la chiude")
    void emissioneReferto() {
        FasciaOraria fascia = fasciaTra(1);
        Appuntamento appuntamento = new Appuntamento(paziente, fascia, null, ADESSO);

        assertThatThrownBy(() -> appuntamento.completa("Diagnosi", null, null, ADESSO))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("non è ancora iniziata");

        Referto referto = appuntamento.completa("Diagnosi", "Terapia", null, ADESSO.plusDays(1).plusMinutes(40));

        assertThat(appuntamento.getStato()).isEqualTo(StatoAppuntamento.COMPLETATO);
        assertThat(referto.getAppuntamento()).isSameAs(appuntamento);
        assertThatThrownBy(() -> appuntamento.completa("Altra diagnosi", null, null, ADESSO.plusDays(2)))
                .isInstanceOf(OperazioneNonConsentitaException.class);
    }

    @Test
    @DisplayName("La soglia segnala i valori sopra il massimo e sotto il minimo")
    void verificaSoglia() {
        SogliaAllerta soglia = new SogliaAllerta(medico, paziente, TipoParametro.PRESSIONE_SISTOLICA, 90.0, 140.0);

        assertThat(soglia.verifica(120)).isEmpty();
        assertThat(soglia.verifica(140)).isEmpty();
        assertThat(soglia.verifica(152)).contains("Pressione sistolica: 152 mmHg, sopra il limite massimo di 140 mmHg");
        assertThat(soglia.verifica(85)).hasValueSatisfying(m -> assertThat(m).contains("sotto il limite minimo"));
    }

    @Test
    @DisplayName("Una soglia richiede almeno un limite e un minimo inferiore al massimo")
    void sogliaNonValida() {
        assertThatThrownBy(() -> new SogliaAllerta(medico, paziente, TipoParametro.GLICEMIA, null, null))
                .isInstanceOf(DatiNonValidiException.class);
        assertThatThrownBy(() -> new SogliaAllerta(medico, paziente, TipoParametro.GLICEMIA, 130.0, 70.0))
                .isInstanceOf(DatiNonValidiException.class);
    }

    @Test
    @DisplayName("I parametri riconoscono i valori fisiologicamente non plausibili")
    void valoriPlausibili() {
        assertThat(TipoParametro.SATURAZIONE.isValorePlausibile(97)).isTrue();
        assertThat(TipoParametro.SATURAZIONE.isValorePlausibile(120)).isFalse();
        assertThat(TipoParametro.GLICEMIA.isValorePlausibile(9999)).isFalse();
    }
}

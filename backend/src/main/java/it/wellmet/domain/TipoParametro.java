package it.wellmet.domain;

/**
 * Parametri di salute che il paziente può registrare. Ogni tipo conosce la propria unità di misura
 * e l'intervallo di valori fisiologicamente plausibili, usato per scartare errori di digitazione.
 */
public enum TipoParametro {
    PRESSIONE_SISTOLICA("Pressione sistolica", "mmHg", 50, 260),
    PRESSIONE_DIASTOLICA("Pressione diastolica", "mmHg", 30, 160),
    FREQUENZA_CARDIACA("Frequenza cardiaca", "bpm", 25, 230),
    GLICEMIA("Glicemia", "mg/dL", 20, 600),
    PESO("Peso", "kg", 2, 350),
    SATURAZIONE("Saturazione ossigeno", "%", 50, 100),
    TEMPERATURA("Temperatura corporea", "°C", 33, 43);

    private final String etichetta;
    private final String unita;
    private final double minimoPlausibile;
    private final double massimoPlausibile;

    TipoParametro(String etichetta, String unita, double minimoPlausibile, double massimoPlausibile) {
        this.etichetta = etichetta;
        this.unita = unita;
        this.minimoPlausibile = minimoPlausibile;
        this.massimoPlausibile = massimoPlausibile;
    }

    public boolean isValorePlausibile(double valore) {
        return valore >= minimoPlausibile && valore <= massimoPlausibile;
    }

    public String getEtichetta() {
        return etichetta;
    }

    public String getUnita() {
        return unita;
    }

    public double getMinimoPlausibile() {
        return minimoPlausibile;
    }

    public double getMassimoPlausibile() {
        return massimoPlausibile;
    }
}

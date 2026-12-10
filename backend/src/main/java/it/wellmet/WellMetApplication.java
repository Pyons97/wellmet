package it.wellmet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto di avvio della piattaforma WellMet, il servizio digitale del Centro Medico Aurora
 * che collega pazienti e medici: prenotazioni, referti e monitoraggio dei parametri di salute.
 */
@SpringBootApplication
public class WellMetApplication {

    public static void main(String[] args) {
        SpringApplication.run(WellMetApplication.class, args);
    }
}

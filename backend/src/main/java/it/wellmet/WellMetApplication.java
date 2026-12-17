package it.wellmet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto di avvio della piattaforma WellMet, il servizio digitale di un centro medico polispecialistico
 * che collega pazienti e medici: prenotazioni, referti e monitoraggio dei parametri di salute.
 */
@SpringBootApplication
public class WellMetApplication {

    public static void main(String[] args) {
        SpringApplication.run(WellMetApplication.class, args);
    }
}

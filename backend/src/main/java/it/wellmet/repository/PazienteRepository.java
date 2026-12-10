package it.wellmet.repository;

import it.wellmet.domain.Paziente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PazienteRepository extends JpaRepository<Paziente, Long> {

    boolean existsByCodiceFiscaleIgnoreCase(String codiceFiscale);
}

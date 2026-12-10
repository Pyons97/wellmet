package it.wellmet.repository;

import it.wellmet.domain.Specializzazione;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpecializzazioneRepository extends JpaRepository<Specializzazione, Long> {

    List<Specializzazione> findAllByOrderByNomeAsc();
}

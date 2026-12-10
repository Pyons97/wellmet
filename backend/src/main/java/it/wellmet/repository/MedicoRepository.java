package it.wellmet.repository;

import it.wellmet.domain.Medico;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    @Query("select m from Medico m join fetch m.specializzazione order by m.cognome")
    List<Medico> findAllConSpecializzazione();

    @Query("select m from Medico m join fetch m.specializzazione s where s.id = :specializzazioneId order by m.cognome")
    List<Medico> findBySpecializzazione(@Param("specializzazioneId") Long specializzazioneId);
}

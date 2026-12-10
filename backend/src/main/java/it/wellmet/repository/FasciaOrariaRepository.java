package it.wellmet.repository;

import it.wellmet.domain.FasciaOraria;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FasciaOrariaRepository extends JpaRepository<FasciaOraria, Long> {

    List<FasciaOraria> findByMedicoIdAndPrenotataFalseAndInizioBetweenOrderByInizio(
            Long medicoId, LocalDateTime dal, LocalDateTime al);

    List<FasciaOraria> findByMedicoIdAndInizioBetweenOrderByInizio(Long medicoId, LocalDateTime dal, LocalDateTime al);

    /** Vero se il medico ha già una fascia che si sovrappone all'intervallo [inizio, fine). */
    @Query("""
            select count(f) > 0 from FasciaOraria f
            where f.medico.id = :medicoId and f.inizio < :fine and f.fine > :inizio
            """)
    boolean esisteSovrapposizione(@Param("medicoId") Long medicoId,
                                  @Param("inizio") LocalDateTime inizio,
                                  @Param("fine") LocalDateTime fine);
}

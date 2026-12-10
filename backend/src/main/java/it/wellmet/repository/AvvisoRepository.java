package it.wellmet.repository;

import it.wellmet.domain.Avviso;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AvvisoRepository extends JpaRepository<Avviso, Long> {

    @Query("""
            select av from Avviso av
            join fetch av.misurazione m join fetch m.paziente join fetch av.soglia s
            where s.medico.id = :medicoId and (:soloNonLetti = false or av.letto = false)
            order by av.creatoIl desc
            """)
    List<Avviso> findPerMedico(@Param("medicoId") Long medicoId, @Param("soloNonLetti") boolean soloNonLetti);

    Optional<Avviso> findByIdAndSogliaMedicoId(Long id, Long medicoId);

    boolean existsBySogliaId(Long sogliaId);

    long countBySogliaMedicoIdAndLettoFalse(Long medicoId);

    long countBySogliaMedicoIdAndMisurazionePazienteIdAndLettoFalse(Long medicoId, Long pazienteId);
}

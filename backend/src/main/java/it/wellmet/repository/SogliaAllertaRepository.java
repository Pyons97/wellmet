package it.wellmet.repository;

import it.wellmet.domain.SogliaAllerta;
import it.wellmet.domain.TipoParametro;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SogliaAllertaRepository extends JpaRepository<SogliaAllerta, Long> {

    List<SogliaAllerta> findByPazienteIdAndTipo(Long pazienteId, TipoParametro tipo);

    List<SogliaAllerta> findByMedicoIdAndPazienteId(Long medicoId, Long pazienteId);

    @Query("select s from SogliaAllerta s join fetch s.medico where s.paziente.id = :pazienteId")
    List<SogliaAllerta> findByPaziente(@Param("pazienteId") Long pazienteId);
}

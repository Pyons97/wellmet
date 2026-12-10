package it.wellmet.repository;

import it.wellmet.domain.Referto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefertoRepository extends JpaRepository<Referto, Long> {

    @Query("""
            select r from Referto r
            join fetch r.appuntamento a join fetch a.paziente join fetch a.fascia f
            join fetch f.medico m join fetch m.specializzazione
            where a.paziente.id = :pazienteId
            order by f.inizio desc
            """)
    List<Referto> findByPaziente(@Param("pazienteId") Long pazienteId);
}

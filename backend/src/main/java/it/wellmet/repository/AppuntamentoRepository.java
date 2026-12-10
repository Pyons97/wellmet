package it.wellmet.repository;

import it.wellmet.domain.Appuntamento;
import it.wellmet.domain.Paziente;
import it.wellmet.domain.StatoAppuntamento;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppuntamentoRepository extends JpaRepository<Appuntamento, Long> {

    @Query("""
            select a from Appuntamento a
            join fetch a.fascia f join fetch f.medico m join fetch m.specializzazione
            where a.paziente.id = :pazienteId
            order by f.inizio desc
            """)
    List<Appuntamento> findByPaziente(@Param("pazienteId") Long pazienteId);

    @Query("""
            select a from Appuntamento a
            join fetch a.fascia f join fetch a.paziente
            where f.medico.id = :medicoId and f.inizio >= :dal and f.inizio < :al
            order by f.inizio
            """)
    List<Appuntamento> findAgendaMedico(@Param("medicoId") Long medicoId,
                                        @Param("dal") LocalDateTime dal,
                                        @Param("al") LocalDateTime al);

    /** Pazienti che hanno (o hanno avuto) almeno una visita non annullata con il medico. */
    @Query("""
            select distinct a.paziente from Appuntamento a
            where a.fascia.medico.id = :medicoId and a.stato <> :escluso
            """)
    List<Paziente> findPazientiDelMedico(@Param("medicoId") Long medicoId,
                                         @Param("escluso") StatoAppuntamento escluso);

    boolean existsByFasciaMedicoIdAndPazienteIdAndStatoNot(Long medicoId, Long pazienteId, StatoAppuntamento stato);

    boolean existsByFasciaId(Long fasciaId);

    /** Vero se il paziente ha già una visita prenotata che si sovrappone all'intervallo indicato. */
    @Query("""
            select count(a) > 0 from Appuntamento a
            where a.paziente.id = :pazienteId and a.stato = it.wellmet.domain.StatoAppuntamento.PRENOTATO
              and a.fascia.inizio < :fine and a.fascia.fine > :inizio
            """)
    boolean pazienteHaVisitaSovrapposta(@Param("pazienteId") Long pazienteId,
                                         @Param("inizio") LocalDateTime inizio,
                                         @Param("fine") LocalDateTime fine);

    @Query("""
            select a from Appuntamento a join fetch a.fascia f
            where f.medico.id = :medicoId and a.paziente.id = :pazienteId and a.stato <> :escluso
            order by f.inizio desc
            """)
    List<Appuntamento> findStoricoMedicoPaziente(@Param("medicoId") Long medicoId,
                                                 @Param("pazienteId") Long pazienteId,
                                                 @Param("escluso") StatoAppuntamento escluso);
}

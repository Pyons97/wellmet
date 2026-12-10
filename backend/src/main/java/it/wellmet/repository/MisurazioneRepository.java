package it.wellmet.repository;

import it.wellmet.domain.Misurazione;
import it.wellmet.domain.TipoParametro;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MisurazioneRepository extends JpaRepository<Misurazione, Long> {

    List<Misurazione> findByPazienteIdOrderByRilevataIlAsc(Long pazienteId);

    List<Misurazione> findByPazienteIdAndTipoOrderByRilevataIlAsc(Long pazienteId, TipoParametro tipo);
}

package it.wellmet.web.dto;

import it.wellmet.domain.Appuntamento;
import it.wellmet.domain.Medico;
import it.wellmet.domain.StatoAppuntamento;
import java.time.LocalDateTime;

public record AppuntamentoDto(Long id, LocalDateTime inizio, LocalDateTime fine, StatoAppuntamento stato,
                              String motivo, Long medicoId, String medico, String specializzazione,
                              Long pazienteId, String paziente, Long refertoId, boolean annullabile) {

    public static AppuntamentoDto da(Appuntamento a, LocalDateTime adesso) {
        Medico medico = a.getMedico();
        Long refertoId = a.getReferto() != null ? a.getReferto().getId() : null;
        return new AppuntamentoDto(a.getId(), a.getFascia().getInizio(), a.getFascia().getFine(), a.getStato(),
                a.getMotivo(), medico.getId(), medico.getNomeCompleto(), medico.getSpecializzazione().getNome(),
                a.getPaziente().getId(), a.getPaziente().getNomeCompleto(), refertoId, a.isAnnullabile(adesso));
    }
}

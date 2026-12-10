package it.wellmet.web.dto;

import it.wellmet.domain.Appuntamento;
import it.wellmet.domain.Referto;
import java.time.LocalDateTime;

public record RefertoDto(Long id, Long appuntamentoId, LocalDateTime dataVisita, String medico,
                         String specializzazione, String paziente, String codiceFiscalePaziente,
                         String motivoVisita, String diagnosi, String terapia, String note, LocalDateTime emessoIl) {

    public static RefertoDto da(Referto r) {
        Appuntamento a = r.getAppuntamento();
        return new RefertoDto(r.getId(), a.getId(), a.getFascia().getInizio(), a.getMedico().getNomeCompleto(),
                a.getMedico().getSpecializzazione().getNome(), a.getPaziente().getNomeCompleto(),
                a.getPaziente().getCodiceFiscale(), a.getMotivo(), r.getDiagnosi(), r.getTerapia(), r.getNote(),
                r.getEmessoIl());
    }
}

package it.wellmet.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.wellmet.domain.TipoParametro;
import it.wellmet.security.UtenteAutenticato;
import it.wellmet.service.AgendaMedicoService;
import it.wellmet.service.MonitoraggioService;
import it.wellmet.web.dto.AppuntamentoDto;
import it.wellmet.web.dto.AvvisoDto;
import it.wellmet.web.dto.FasciaDto;
import it.wellmet.web.dto.GeneraFasceRequest;
import it.wellmet.web.dto.MisurazioneDto;
import it.wellmet.web.dto.PazienteSintesiDto;
import it.wellmet.web.dto.RefertoDto;
import it.wellmet.web.dto.RefertoRequest;
import it.wellmet.web.dto.RiepilogoMedicoDto;
import it.wellmet.web.dto.SogliaDto;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Area riservata al medico: agenda, referti e monitoraggio dei pazienti in cura. */
@RestController
@RequestMapping("/api/medico")
@Tag(name = "4. Area medico", description = "Agenda, disponibilità, referti e monitoraggio dei pazienti (ruolo MEDICO)")
public class MedicoController {

    private final AgendaMedicoService agenda;
    private final MonitoraggioService monitoraggio;

    public MedicoController(AgendaMedicoService agenda, MonitoraggioService monitoraggio) {
        this.agenda = agenda;
        this.monitoraggio = monitoraggio;
    }

    @GetMapping("/riepilogo")
    @Operation(summary = "Indicatori sintetici per la home del medico")
    public RiepilogoMedicoDto riepilogo(@AuthenticationPrincipal Jwt token) {
        return agenda.riepilogo(UtenteAutenticato.id(token));
    }

    @GetMapping("/agenda")
    @Operation(summary = "Visite in agenda nel periodo indicato (di default i prossimi 7 giorni)")
    public List<AppuntamentoDto> agenda(@AuthenticationPrincipal Jwt token,
                                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dal,
                                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate al) {
        return agenda.agenda(UtenteAutenticato.id(token), dal, al);
    }

    @GetMapping("/fasce")
    @Operation(summary = "Le mie fasce orarie (libere e prenotate)")
    public List<FasciaDto> fasce(@AuthenticationPrincipal Jwt token,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dal,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate al) {
        return agenda.fasce(UtenteAutenticato.id(token), dal, al);
    }

    @PostMapping("/fasce")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Apre nuove disponibilità in una giornata, divise in fasce di durata fissa")
    public List<FasciaDto> generaFasce(@AuthenticationPrincipal Jwt token, @Valid @RequestBody GeneraFasceRequest richiesta) {
        return agenda.generaFasce(UtenteAutenticato.id(token), richiesta);
    }

    @DeleteMapping("/fasce/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina una fascia non prenotata")
    public void eliminaFascia(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        agenda.eliminaFascia(UtenteAutenticato.id(token), id);
    }

    @PostMapping("/appuntamenti/{id}/referto")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Chiude la visita emettendo il referto", description = "Il referto diventa subito consultabile dal paziente.")
    public RefertoDto emettiReferto(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                    @Valid @RequestBody RefertoRequest richiesta) {
        return agenda.emettiReferto(UtenteAutenticato.id(token), id, richiesta);
    }

    @GetMapping("/pazienti")
    @Operation(summary = "I miei pazienti, ordinati per numero di avvisi da leggere")
    public List<PazienteSintesiDto> pazienti(@AuthenticationPrincipal Jwt token) {
        return monitoraggio.pazientiDelMedico(UtenteAutenticato.id(token));
    }

    @GetMapping("/pazienti/{id}")
    @Operation(summary = "Scheda di un paziente in cura")
    public PazienteSintesiDto paziente(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        return monitoraggio.pazientePerMedico(UtenteAutenticato.id(token), id);
    }

    @GetMapping("/pazienti/{id}/misurazioni")
    @Operation(summary = "Misurazioni di un paziente in cura")
    public List<MisurazioneDto> misurazioni(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                            @RequestParam(required = false) TipoParametro tipo) {
        return monitoraggio.misurazioniPerMedico(UtenteAutenticato.id(token), id, tipo);
    }

    @GetMapping("/pazienti/{id}/referti")
    @Operation(summary = "Storico dei referti di un paziente in cura")
    public List<RefertoDto> referti(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        return monitoraggio.refertiPerMedico(UtenteAutenticato.id(token), id);
    }

    @GetMapping("/pazienti/{id}/soglie")
    @Operation(summary = "Soglie di allerta che ho impostato per il paziente")
    public List<SogliaDto> soglie(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        return monitoraggio.soglieImpostate(UtenteAutenticato.id(token), id);
    }

    @PutMapping("/pazienti/{id}/soglie")
    @Operation(summary = "Imposta, modifica o rimuove le soglie di allerta per il paziente")
    public List<SogliaDto> aggiornaSoglie(@AuthenticationPrincipal Jwt token, @PathVariable Long id,
                                          @Valid @RequestBody List<@Valid SogliaDto> soglie) {
        return monitoraggio.aggiornaSoglie(UtenteAutenticato.id(token), id, soglie);
    }

    @GetMapping("/avvisi")
    @Operation(summary = "Avvisi generati dalle misurazioni fuori soglia dei miei pazienti")
    public List<AvvisoDto> avvisi(@AuthenticationPrincipal Jwt token,
                                  @RequestParam(defaultValue = "false") boolean soloNonLetti) {
        return monitoraggio.avvisi(UtenteAutenticato.id(token), soloNonLetti);
    }

    @PostMapping("/avvisi/{id}/letto")
    @Operation(summary = "Segna un avviso come letto")
    public AvvisoDto segnaLetto(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        return monitoraggio.segnaAvvisoLetto(UtenteAutenticato.id(token), id);
    }
}

package it.wellmet.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.wellmet.domain.TipoParametro;
import it.wellmet.security.UtenteAutenticato;
import it.wellmet.service.MonitoraggioService;
import it.wellmet.service.PrenotazioneService;
import it.wellmet.web.dto.AppuntamentoDto;
import it.wellmet.web.dto.MisurazioneDto;
import it.wellmet.web.dto.MisurazioneRequest;
import it.wellmet.web.dto.PrenotazioneRequest;
import it.wellmet.web.dto.RefertoDto;
import it.wellmet.web.dto.SogliaDto;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Area riservata al paziente: tutte le operazioni riguardano solo i dati dell'utente autenticato. */
@RestController
@RequestMapping("/api/paziente")
@Tag(name = "3. Area paziente", description = "Prenotazioni, referti e diario della salute (ruolo PAZIENTE)")
public class PazienteController {

    private final PrenotazioneService prenotazioni;
    private final MonitoraggioService monitoraggio;

    public PazienteController(PrenotazioneService prenotazioni, MonitoraggioService monitoraggio) {
        this.prenotazioni = prenotazioni;
        this.monitoraggio = monitoraggio;
    }

    @GetMapping("/appuntamenti")
    @Operation(summary = "I miei appuntamenti (passati e futuri)")
    public List<AppuntamentoDto> appuntamenti(@AuthenticationPrincipal Jwt token) {
        return prenotazioni.appuntamentiDelPaziente(UtenteAutenticato.id(token));
    }

    @PostMapping("/appuntamenti")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Prenota una visita in una fascia oraria libera")
    public AppuntamentoDto prenota(@AuthenticationPrincipal Jwt token, @Valid @RequestBody PrenotazioneRequest richiesta) {
        return prenotazioni.prenota(UtenteAutenticato.id(token), richiesta);
    }

    @PostMapping("/appuntamenti/{id}/annulla")
    @Operation(summary = "Annulla una visita (fino a 24 ore prima)")
    public AppuntamentoDto annulla(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        return prenotazioni.annulla(UtenteAutenticato.id(token), id);
    }

    @GetMapping("/referti")
    @Operation(summary = "I miei referti")
    public List<RefertoDto> referti(@AuthenticationPrincipal Jwt token) {
        return monitoraggio.refertiDelPaziente(UtenteAutenticato.id(token));
    }

    @GetMapping("/referti/{id}")
    @Operation(summary = "Dettaglio di un mio referto")
    public RefertoDto referto(@AuthenticationPrincipal Jwt token, @PathVariable Long id) {
        return monitoraggio.refertoDelPaziente(UtenteAutenticato.id(token), id);
    }

    @GetMapping("/misurazioni")
    @Operation(summary = "Il mio diario della salute, filtrabile per parametro")
    public List<MisurazioneDto> misurazioni(@AuthenticationPrincipal Jwt token,
                                            @RequestParam(required = false) TipoParametro tipo) {
        return monitoraggio.misurazioniDelPaziente(UtenteAutenticato.id(token), tipo);
    }

    @PostMapping("/misurazioni")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra una nuova misurazione",
            description = "Se il valore supera una soglia impostata da un medico curante, viene generato un avviso per il medico.")
    public MisurazioneDto registra(@AuthenticationPrincipal Jwt token, @Valid @RequestBody MisurazioneRequest richiesta) {
        return monitoraggio.registraMisurazione(UtenteAutenticato.id(token), richiesta);
    }

    @GetMapping("/soglie")
    @Operation(summary = "Gli obiettivi di valore fissati dai miei medici")
    public List<SogliaDto> soglie(@AuthenticationPrincipal Jwt token) {
        return monitoraggio.soglieDelPaziente(UtenteAutenticato.id(token));
    }
}

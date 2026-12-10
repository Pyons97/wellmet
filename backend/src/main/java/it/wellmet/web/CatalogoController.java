package it.wellmet.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.wellmet.service.CatalogoService;
import it.wellmet.web.dto.FasciaDto;
import it.wellmet.web.dto.MedicoDto;
import it.wellmet.web.dto.SpecializzazioneDto;
import it.wellmet.web.dto.TipoParametroDto;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "2. Catalogo", description = "Specialità, medici, disponibilità e parametri di salute gestiti")
public class CatalogoController {

    private final CatalogoService catalogo;

    public CatalogoController(CatalogoService catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping("/specializzazioni")
    @Operation(summary = "Elenco delle specialità del centro")
    public List<SpecializzazioneDto> specializzazioni() {
        return catalogo.specializzazioni();
    }

    @GetMapping("/medici")
    @Operation(summary = "Elenco dei medici, filtrabile per specialità")
    public List<MedicoDto> medici(@RequestParam(required = false) Long specializzazioneId) {
        return catalogo.medici(specializzazioneId);
    }

    @GetMapping("/medici/{id}/fasce-libere")
    @Operation(summary = "Fasce orarie libere di un medico", description = "Di default restituisce le prossime due settimane.")
    public List<FasciaDto> fasceLibere(@PathVariable Long id,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dal,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate al) {
        return catalogo.fasceLibere(id, dal, al);
    }

    @GetMapping("/parametri")
    @Operation(summary = "Parametri di salute monitorabili, con unità di misura e valori plausibili")
    public List<TipoParametroDto> parametri() {
        return catalogo.parametri();
    }
}

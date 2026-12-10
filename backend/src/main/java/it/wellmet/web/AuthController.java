package it.wellmet.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.wellmet.security.UtenteAutenticato;
import it.wellmet.service.AuthService;
import it.wellmet.web.dto.LoginRequest;
import it.wellmet.web.dto.LoginResponse;
import it.wellmet.web.dto.RegistrazioneRequest;
import it.wellmet.web.dto.UtenteDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "1. Autenticazione", description = "Accesso, registrazione dei pazienti e profilo dell'utente")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Accesso con email e password", description = "Restituisce il token JWT da usare nelle richieste successive.")
    public LoginResponse login(@Valid @RequestBody LoginRequest richiesta) {
        return authService.login(richiesta);
    }

    @PostMapping("/registrazione")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements
    @Operation(summary = "Registrazione di un nuovo paziente")
    public LoginResponse registra(@Valid @RequestBody RegistrazioneRequest richiesta) {
        return authService.registraPaziente(richiesta);
    }

    @GetMapping("/me")
    @Operation(summary = "Profilo dell'utente autenticato")
    public UtenteDto profilo(@AuthenticationPrincipal Jwt token) {
        return authService.profilo(UtenteAutenticato.id(token));
    }
}

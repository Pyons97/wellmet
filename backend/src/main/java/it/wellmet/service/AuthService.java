package it.wellmet.service;

import it.wellmet.domain.Paziente;
import it.wellmet.domain.Utente;
import it.wellmet.exception.CredenzialiNonValideException;
import it.wellmet.exception.DatiNonValidiException;
import it.wellmet.exception.OperazioneNonConsentitaException;
import it.wellmet.exception.RisorsaNonTrovataException;
import it.wellmet.repository.PazienteRepository;
import it.wellmet.repository.UtenteRepository;
import it.wellmet.security.TokenService;
import it.wellmet.web.dto.LoginRequest;
import it.wellmet.web.dto.LoginResponse;
import it.wellmet.web.dto.RegistrazioneRequest;
import it.wellmet.web.dto.UtenteDto;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Autenticazione degli utenti e registrazione di nuovi pazienti. */
@Service
public class AuthService {

    /** BCrypt considera al massimo 72 byte: le lettere accentate e i simboli ne occupano più di uno. */
    private static final int BYTE_MASSIMI_PASSWORD = 72;

    private final UtenteRepository utenti;
    private final PazienteRepository pazienti;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UtenteRepository utenti, PazienteRepository pazienti,
                       PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.utenti = utenti;
        this.pazienti = pazienti;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest richiesta) {
        Utente utente = utenti.findByEmailIgnoreCase(richiesta.email().trim())
                .filter(u -> passwordEncoder.matches(richiesta.password(), u.getPasswordHash()))
                .orElseThrow(CredenzialiNonValideException::new);
        return new LoginResponse(tokenService.generaToken(utente), UtenteDto.da(utente));
    }

    /** I medici sono censiti dal centro; online si possono registrare solo i pazienti. */
    @Transactional
    public LoginResponse registraPaziente(RegistrazioneRequest r) {
        if (utenti.existsByEmailIgnoreCase(r.email().trim())) {
            throw new OperazioneNonConsentitaException("Esiste già un account registrato con questa email");
        }
        if (r.password().getBytes(StandardCharsets.UTF_8).length > BYTE_MASSIMI_PASSWORD) {
            throw new DatiNonValidiException(
                    "La password è troppo lunga: con lettere accentate o simboli il limite scende sotto i 72 caratteri");
        }
        if (pazienti.existsByCodiceFiscaleIgnoreCase(r.codiceFiscale().trim())) {
            throw new OperazioneNonConsentitaException("Esiste già un paziente registrato con questo codice fiscale");
        }
        String telefono = r.telefono() == null || r.telefono().isBlank() ? null : r.telefono().trim();
        Paziente paziente = pazienti.save(new Paziente(r.email(), passwordEncoder.encode(r.password()),
                r.nome(), r.cognome(), r.codiceFiscale(), r.dataNascita(), telefono));
        return new LoginResponse(tokenService.generaToken(paziente), UtenteDto.da(paziente));
    }

    @Transactional(readOnly = true)
    public UtenteDto profilo(Long idUtente) {
        return utenti.findById(idUtente)
                .map(UtenteDto::da)
                .orElseThrow(() -> new RisorsaNonTrovataException("Utente non trovato"));
    }
}

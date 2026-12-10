package it.wellmet.security;

import it.wellmet.domain.Utente;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Emette i token JWT consegnati al client dopo il login. */
@Service
public class TokenService {

    public static final String CLAIM_RUOLO = "ruolo";

    private final JwtEncoder encoder;
    private final Duration durata;
    private final Clock clock;

    public TokenService(JwtEncoder encoder, @Value("${wellmet.jwt.durata-minuti}") long durataMinuti, Clock clock) {
        this.encoder = encoder;
        this.durata = Duration.ofMinutes(durataMinuti);
        this.clock = clock;
    }

    public String generaToken(Utente utente) {
        Instant adesso = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("wellmet")
                .issuedAt(adesso)
                .expiresAt(adesso.plus(durata))
                .subject(String.valueOf(utente.getId()))
                .claim(CLAIM_RUOLO, utente.getRuolo().name())
                .claim("nome", utente.getNomeCompleto())
                .build();
        JwsHeader intestazione = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(intestazione, claims)).getTokenValue();
    }
}

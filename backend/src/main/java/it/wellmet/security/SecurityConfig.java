package it.wellmet.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.DispatcherType;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Configurazione della sicurezza.
 * L'API è stateless: a ogni richiesta il client invia un token JWT firmato (HMAC-SHA256)
 * che contiene l'id dell'utente e il suo ruolo. Le aree /api/paziente e /api/medico
 * sono accessibili solo al ruolo corrispondente.
 */
@Configuration
public class SecurityConfig {

    private final SecretKey chiave;
    private final List<String> originiConsentite;

    public SecurityConfig(@Value("${wellmet.jwt.secret}") String segreto,
                          @Value("${wellmet.cors.origini-consentite}") List<String> originiConsentite) {
        byte[] byteChiave = segreto.getBytes(StandardCharsets.UTF_8);
        if (byteChiave.length < 32) {
            throw new IllegalStateException("La chiave JWT deve essere lunga almeno 32 byte");
        }
        this.chiave = new SecretKeySpec(byteChiave, "HmacSHA256");
        this.originiConsentite = originiConsentite;
    }

    @Bean
    public SecurityFilterChain filtriSicurezza(HttpSecurity http, ErroriSicurezza errori) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // nessun cookie di sessione: il CSRF non si applica
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // un errore interno non va mascherato da "token mancante"
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/registrazione").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/v3/api-docs.yaml").permitAll()
                        .requestMatchers("/api/paziente/**").hasRole("PAZIENTE")
                        .requestMatchers("/api/medico/**").hasRole("MEDICO")
                        .anyRequest().authenticated())
                // 401 e 403 nel formato Problem Details, come gli errori prodotti dai controller
                .exceptionHandling(e -> e.authenticationEntryPoint(errori).accessDeniedHandler(errori))
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertitoreRuoli()))
                        .authenticationEntryPoint(errori)
                        .accessDeniedHandler(errori));
        return http.build();
    }

    /** Trasforma il claim "ruolo" del token (es. MEDICO) nell'autorità Spring "ROLE_MEDICO". */
    private JwtAuthenticationConverter convertitoreRuoli() {
        JwtGrantedAuthoritiesConverter autorita = new JwtGrantedAuthoritiesConverter();
        autorita.setAuthoritiesClaimName(TokenService.CLAIM_RUOLO);
        autorita.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertitore = new JwtAuthenticationConverter();
        convertitore.setJwtGrantedAuthoritiesConverter(autorita);
        return convertitore;
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(chiave));
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(chiave).macAlgorithm(MacAlgorithm.HS256).build();
    }

    /** BCrypt: le password non vengono mai salvate in chiaro. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(originiConsentite);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource sorgente = new UrlBasedCorsConfigurationSource();
        sorgente.registerCorsConfiguration("/api/**", cors);
        return sorgente;
    }
}

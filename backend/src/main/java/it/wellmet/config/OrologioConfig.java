package it.wellmet.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * L'orologio di sistema è un bean: i servizi non chiamano mai LocalDateTime.now() direttamente,
 * così nei test si può sostituire con un orologio fisso e verificare le regole legate al tempo.
 */
@Configuration
public class OrologioConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}

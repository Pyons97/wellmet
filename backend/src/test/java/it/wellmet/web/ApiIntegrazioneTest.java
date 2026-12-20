package it.wellmet.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.wellmet.config.DatiDimostrativi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/**
 * Test di integrazione: avviano l'intera applicazione (database con dati dimostrativi incluso)
 * e chiamano le API come farebbe il frontend. Ogni test è eseguito in una transazione annullata
 * al termine, così i test restano indipendenti tra loro.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiIntegrazioneTest {

    private static final String ROSSI = "mario.rossi@example.com";
    private static final String BIANCHI = "anna.bianchi@example.com";
    private static final String FERRI = "elena.ferri@centromedico.example";
    private static final String GALLO = "andrea.gallo@centromedico.example";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private String token(String email) throws Exception {
        String password = email.endsWith("@centromedico.example")
                ? DatiDimostrativi.PASSWORD_MEDICI : DatiDimostrativi.PASSWORD_PAZIENTI;
        String risposta = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new LoginBody(email, password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(risposta).get("token").asText();
    }

    private static MockHttpServletRequestBuilder conToken(MockHttpServletRequestBuilder richiesta, String token) {
        return richiesta.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    private JsonNode leggi(MockHttpServletRequestBuilder richiesta) throws Exception {
        return json.readTree(mvc.perform(richiesta).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }

    private Long idMedico(String token, String cognome) throws Exception {
        for (JsonNode medico : leggi(conToken(get("/api/medici"), token))) {
            if (medico.get("nomeCompleto").asText().endsWith(cognome)) {
                return medico.get("id").asLong();
            }
        }
        throw new IllegalStateException("Medico non trovato: " + cognome);
    }

    private Long idPaziente(String tokenMedico, String cognome) throws Exception {
        for (JsonNode paziente : leggi(conToken(get("/api/medico/pazienti"), tokenMedico))) {
            if (paziente.get("cognome").asText().equals(cognome)) {
                return paziente.get("id").asLong();
            }
        }
        throw new IllegalStateException("Paziente non trovato: " + cognome);
    }

    record LoginBody(String email, String password) {
    }

    @Test
    @DisplayName("Login: credenziali corrette restituiscono un token, quelle errate 401")
    void login() throws Exception {
        assertThat(token(ROSSI)).isNotBlank();

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new LoginBody(ROSSI, "sbagliata"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email o password non corretti"));
    }

    @Test
    @DisplayName("Autorizzazione ed errori: senza token o con token non valido 401, un paziente nell'area medico 403, "
            + "un indirizzo inesistente 404, sempre in formato Problem Details")
    void autorizzazione() throws Exception {
        mvc.perform(get("/api/paziente/appuntamenti"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer")))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Accesso richiesto"))
                .andExpect(jsonPath("$.instance").value("/api/paziente/appuntamenti"));
        mvc.perform(conToken(get("/api/paziente/appuntamenti"), "token-manomesso"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Accesso richiesto"));
        mvc.perform(conToken(get("/api/medico/agenda"), token(ROSSI)))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Accesso negato"))
                .andExpect(jsonPath("$.detail").value("Non hai i permessi per questa operazione"));
        mvc.perform(conToken(get("/api/paziente/appuntamenti"), token(FERRI))).andExpect(status().isForbidden());
        mvc.perform(conToken(get("/api/indirizzo-inesistente"), token(ROSSI)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Risorsa non trovata"));
    }

    @Test
    @DisplayName("Registrazione di un nuovo paziente, rifiuto di un'email già usata e di una password troppo lunga")
    void registrazione() throws Exception {
        String corpo = """
                {"nome":"Laura","cognome":"Neri","email":"laura.neri@example.com","password":"Password123",
                 "codiceFiscale":"NRELRA90A41F205X","dataNascita":"1990-01-01","telefono":""}""";
        mvc.perform(post("/api/auth/registrazione").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.utente.ruolo").value("PAZIENTE"));
        mvc.perform(post("/api/auth/registrazione").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict());

        // 40 lettere accentate sono 80 byte: oltre il limite di BCrypt anche se i caratteri sono meno di 72
        String passwordAccentata = corpo.replace("laura.neri@", "laura.neri2@").replace("NRELRA90A41F205X", "NRELRA90A41F205Y")
                .replace("Password123", "è".repeat(40));
        mvc.perform(post("/api/auth/registrazione").contentType(MediaType.APPLICATION_JSON).content(passwordAccentata))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(startsWith("La password è troppo lunga")));
    }

    @Test
    @DisplayName("Prenotazione: la fascia diventa occupata e non può essere prenotata da un altro paziente")
    void prenotazione() throws Exception {
        String tokenRossi = token(ROSSI);
        Long santoro = idMedico(tokenRossi, "Santoro");
        JsonNode fasce = leggi(conToken(get("/api/medici/" + santoro + "/fasce-libere"), tokenRossi));
        assertThat(fasce).isNotEmpty();
        long fasciaId = fasce.get(0).get("id").asLong();
        String corpo = "{\"fasciaId\":" + fasciaId + ",\"motivo\":\"Controllo nei\"}";

        mvc.perform(conToken(post("/api/paziente/appuntamenti"), tokenRossi)
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stato").value("PRENOTATO"))
                .andExpect(jsonPath("$.medico").value("Dott.ssa Giulia Santoro"));

        JsonNode fasceDopo = leggi(conToken(get("/api/medici/" + santoro + "/fasce-libere"), tokenRossi));
        assertThat(fasceDopo.findValuesAsText("id")).doesNotContain(String.valueOf(fasciaId));

        mvc.perform(conToken(post("/api/paziente/appuntamenti"), token(BIANCHI))
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("La fascia oraria selezionata è già stata prenotata"));
    }

    @Test
    @DisplayName("Monitoraggio: una misurazione fuori soglia genera un avviso per il medico curante")
    void avvisoFuoriSoglia() throws Exception {
        String tokenFerri = token(FERRI);
        long avvisiPrima = leggi(conToken(get("/api/medico/riepilogo"), tokenFerri)).get("avvisiNonLetti").asLong();

        mvc.perform(conToken(post("/api/paziente/misurazioni"), token(ROSSI))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"PRESSIONE_SISTOLICA\",\"valore\":171}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fuoriSoglia").value(true));

        long avvisiDopo = leggi(conToken(get("/api/medico/riepilogo"), tokenFerri)).get("avvisiNonLetti").asLong();
        assertThat(avvisiDopo).isEqualTo(avvisiPrima + 1);
        JsonNode ultimo = leggi(conToken(get("/api/medico/avvisi?soloNonLetti=true"), tokenFerri)).get(0);
        assertThat(ultimo.get("messaggio").asText()).contains("171 mmHg");
    }

    @Test
    @DisplayName("Monitoraggio: un valore non plausibile viene rifiutato")
    void valoreNonPlausibile() throws Exception {
        mvc.perform(conToken(post("/api/paziente/misurazioni"), token(ROSSI))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"SATURAZIONE\",\"valore\":140}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Riservatezza: un medico non vede i dati di un paziente che non ha in cura")
    void relazioneDiCura() throws Exception {
        String tokenFerri = token(FERRI);
        Long rossi = idPaziente(tokenFerri, "Rossi");

        mvc.perform(conToken(get("/api/medico/pazienti/" + rossi + "/misurazioni"), tokenFerri))
                .andExpect(status().isOk());
        mvc.perform(conToken(get("/api/medico/pazienti/" + rossi + "/misurazioni"), token(GALLO)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Referto: il medico chiude la visita svolta e il paziente lo trova tra i suoi referti")
    void emissioneReferto() throws Exception {
        String tokenFerri = token(FERRI);
        String tokenRossi = token(ROSSI);
        int refertiPrima = leggi(conToken(get("/api/paziente/referti"), tokenRossi)).size();

        JsonNode daRefertare = null;
        for (JsonNode a : leggi(conToken(get("/api/paziente/appuntamenti"), tokenRossi))) {
            if (a.get("stato").asText().equals("PRENOTATO") && !a.get("annullabile").asBoolean()
                    && a.get("medico").asText().endsWith("Ferri")) {
                daRefertare = a;
            }
        }
        assertThat(daRefertare).as("visita svolta e non refertata nei dati dimostrativi").isNotNull();

        mvc.perform(conToken(post("/api/medico/appuntamenti/" + daRefertare.get("id").asLong() + "/referto"), tokenFerri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"diagnosi\":\"Pressione in miglioramento\",\"terapia\":\"Proseguire ramipril\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paziente").value("Mario Rossi"));

        assertThat(leggi(conToken(get("/api/paziente/referti"), tokenRossi))).hasSize(refertiPrima + 1);
    }

    @Test
    @DisplayName("Soglie: il medico le aggiorna e il paziente le vede come obiettivi; un parametro ripetuto è rifiutato")
    void aggiornamentoSoglie() throws Exception {
        String tokenFerri = token(FERRI);
        Long bianchi = idPaziente(tokenFerri, "Bianchi");

        mvc.perform(conToken(put("/api/medico/pazienti/" + bianchi + "/soglie"), tokenFerri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"tipo\":\"FREQUENZA_CARDIACA\",\"minimo\":50,\"massimo\":95}]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].massimo").value(95.0));

        mvc.perform(conToken(get("/api/paziente/soglie"), token(BIANCHI)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].medico").value("Dott.ssa Elena Ferri"));

        mvc.perform(conToken(put("/api/medico/pazienti/" + bianchi + "/soglie"), tokenFerri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"tipo\":\"PESO\",\"massimo\":90},{\"tipo\":\"PESO\",\"massimo\":95}]"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @DisplayName("Documentazione OpenAPI pubblica, con le risposte di errore di ogni operazione")
    void documentazioneApi() throws Exception {
        JsonNode specifica = leggi(get("/v3/api-docs"));
        JsonNode prenota = specifica.at("/paths/~1api~1paziente~1appuntamenti/post/responses");
        assertThat(prenota.fieldNames()).toIterable().containsExactly("201", "400", "401", "403", "404", "409");
        assertThat(specifica.at("/components/schemas/Problema/properties/detail").isMissingNode()).isFalse();

        mvc.perform(get("/v3/api-docs.yaml")).andExpect(status().isOk());
    }
}

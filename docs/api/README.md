# Documentazione delle API REST

Le API di WellMet sono descritte con lo standard **OpenAPI 3.1**, generato automaticamente dal codice
con springdoc-openapi. Con il backend avviato la documentazione è consultabile e provabile su
<http://localhost:8080/swagger-ui.html>.

- [`openapi.json`](openapi.json) e [`openapi.yaml`](openapi.yaml): la specifica completa esportata dal backend.
- Autenticazione: `POST /api/auth/login` restituisce un token JWT da inviare nell'header
  `Authorization: Bearer <token>` (in Swagger UI: pulsante **Authorize**).
- Errori: formato *Problem Details* (RFC 9457), schema `Problema`; per i dati non validi il campo
  `errori` riporta il messaggio di ogni campo.

## Elenco degli endpoint (29)

### 1. Autenticazione

Accesso, registrazione dei pazienti e profilo dell'utente

| Metodo | Percorso | Descrizione | Risposte |
|---|---|---|---|
| `POST` | `/api/auth/login` | Accesso con email e password | 200, 400, 401 |
| `GET` | `/api/auth/me` | Profilo dell'utente autenticato | 200, 401 |
| `POST` | `/api/auth/registrazione` | Registrazione di un nuovo paziente | 201, 400, 409 |

### 2. Catalogo

Specialità, medici, disponibilità e parametri di salute gestiti

| Metodo | Percorso | Descrizione | Risposte |
|---|---|---|---|
| `GET` | `/api/medici` | Elenco dei medici, filtrabile per specialità | 200, 400, 401 |
| `GET` | `/api/medici/{id}/fasce-libere` | Fasce orarie libere di un medico | 200, 400, 401, 404 |
| `GET` | `/api/parametri` | Parametri di salute monitorabili, con unità di misura e valori plausibili | 200, 401 |
| `GET` | `/api/specializzazioni` | Elenco delle specialità del centro | 200, 401 |

### 3. Area paziente

Prenotazioni, referti e diario della salute (ruolo PAZIENTE)

| Metodo | Percorso | Descrizione | Risposte |
|---|---|---|---|
| `GET` | `/api/paziente/appuntamenti` | I miei appuntamenti (passati e futuri) | 200, 401, 403 |
| `POST` | `/api/paziente/appuntamenti` | Prenota una visita in una fascia oraria libera | 201, 400, 401, 403, 404, 409 |
| `POST` | `/api/paziente/appuntamenti/{id}/annulla` | Annulla una visita (fino a 24 ore prima) | 200, 400, 401, 403, 404, 409 |
| `GET` | `/api/paziente/misurazioni` | Il mio diario della salute, filtrabile per parametro | 200, 400, 401, 403 |
| `POST` | `/api/paziente/misurazioni` | Registra una nuova misurazione | 201, 400, 401, 403 |
| `GET` | `/api/paziente/referti` | I miei referti | 200, 401, 403 |
| `GET` | `/api/paziente/referti/{id}` | Dettaglio di un mio referto | 200, 400, 401, 403, 404 |
| `GET` | `/api/paziente/soglie` | Gli obiettivi di valore fissati dai miei medici | 200, 401, 403 |

### 4. Area medico

Agenda, disponibilità, referti e monitoraggio dei pazienti (ruolo MEDICO)

| Metodo | Percorso | Descrizione | Risposte |
|---|---|---|---|
| `GET` | `/api/medico/agenda` | Visite in agenda nel periodo indicato (di default i prossimi 7 giorni) | 200, 400, 401, 403 |
| `POST` | `/api/medico/appuntamenti/{id}/referto` | Chiude la visita emettendo il referto | 201, 400, 401, 403, 404, 409 |
| `GET` | `/api/medico/avvisi` | Avvisi generati dalle misurazioni fuori soglia dei miei pazienti | 200, 400, 401, 403 |
| `POST` | `/api/medico/avvisi/{id}/letto` | Segna un avviso come letto | 200, 400, 401, 403, 404 |
| `GET` | `/api/medico/fasce` | Le mie fasce orarie (libere e prenotate) | 200, 400, 401, 403 |
| `POST` | `/api/medico/fasce` | Apre nuove disponibilità in una giornata, divise in fasce di durata fissa | 201, 400, 401, 403, 409 |
| `DELETE` | `/api/medico/fasce/{id}` | Elimina una fascia non prenotata | 204, 400, 401, 403, 404, 409 |
| `GET` | `/api/medico/pazienti` | I miei pazienti, ordinati per numero di avvisi da leggere | 200, 401, 403 |
| `GET` | `/api/medico/pazienti/{id}` | Scheda di un paziente in cura | 200, 400, 401, 403, 404 |
| `GET` | `/api/medico/pazienti/{id}/misurazioni` | Misurazioni di un paziente in cura | 200, 400, 401, 403, 404 |
| `GET` | `/api/medico/pazienti/{id}/referti` | Storico dei referti di un paziente in cura | 200, 400, 401, 403, 404 |
| `GET` | `/api/medico/pazienti/{id}/soglie` | Soglie di allerta che ho impostato per il paziente | 200, 400, 401, 403, 404 |
| `PUT` | `/api/medico/pazienti/{id}/soglie` | Imposta, modifica o rimuove le soglie di allerta per il paziente | 200, 400, 401, 403, 404 |
| `GET` | `/api/medico/riepilogo` | Indicatori sintetici per la home del medico | 200, 401, 403 |

## Codici di risposta

| Codice | Significato |
|---|---|
| 200 / 201 / 204 | Operazione riuscita (201: risorsa creata; 204: eliminata, senza contenuto) |
| 400 | Dati non validi (campi obbligatori, formati, valori non plausibili, date incoerenti) |
| 401 | Token mancante, scaduto o non valido; al login: credenziali errate |
| 403 | Ruolo non autorizzato (ad esempio un paziente che chiama l'area medico) |
| 404 | Risorsa inesistente o non accessibile all'utente (ad esempio un paziente non in cura) |
| 409 | Conflitto con lo stato dei dati (fascia già prenotata, annullamento oltre il termine, email già registrata…) |

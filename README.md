# WellMet – Centro Medico Polispecialistico

Applicazione web full-stack basata su API REST per un centro medico polispecialistico privato, di fantasia.
WellMet accompagna il paziente lungo tutto il percorso di cura:

**prenotazione → visita → referto online → monitoraggio della salute da casa**

Project Work del corso di laurea in Informatica per le Aziende Digitali (L-31) – Tema 1 *La digitalizzazione dell'impresa*,
traccia PW 16 *Sviluppo di una applicazione full-stack API-based per un'organizzazione del settore sanitario*.

## Funzionalità

| Area paziente | Area medico |
|---|---|
| Registrazione e accesso | Home con indicatori (visite di oggi, da refertare, avvisi) |
| Prenotazione guidata con ricerca: specialità → medico → giorno e orario | Agenda settimanale |
| Annullamento online fino a 24 ore prima | Apertura delle disponibilità in fasce di durata fissa |
| Referti consultabili e stampabili in PDF | Chiusura della visita con emissione del referto |
| Diario della salute (pressione, glicemia, peso…) con grafici | Elenco dei pazienti in cura e scheda con andamento dei parametri |
| Obiettivi di valore indicati dai medici | Soglie di allerta per paziente e **avvisi automatici** sui valori fuori soglia |

## Architettura

```
┌──────────────────────┐   HTTP/JSON + token JWT   ┌──────────────────────────────┐
│ Frontend React (Vite)│ ────────────────────────▶ │ Backend Java Spring Boot      │
│ localhost:5173       │ ◀──────────────────────── │ API REST  localhost:8080      │
└──────────────────────┘                           │  controller → service → JPA   │
                                                   │  database H2 (relazionale)    │
                                                   └──────────────────────────────┘
```

- **Backend** (`backend/`): Java 17+, Spring Boot 3.5, Spring Web, Spring Data JPA (Hibernate), Spring Security con token JWT,
  Bean Validation, documentazione OpenAPI/Swagger con springdoc. Struttura a livelli:
  - `domain` – entità del modello (Utente astratto → Paziente/Medico, FasciaOraria, Appuntamento, Referto, Misurazione, SogliaAllerta, Avviso)
    con le regole di business incapsulate nei metodi;
  - `repository` – accesso ai dati con Spring Data JPA;
  - `service` – casi d'uso e transazioni;
  - `web` – controller REST, DTO e gestione centralizzata degli errori (formato *Problem Details*, RFC 9457);
  - `security` – configurazione della sicurezza e emissione dei token.
- **Frontend** (`frontend/`): React 19 con React Router e Chart.js, costruito con Vite. In sviluppo le chiamate a `/api`
  sono inoltrate al backend.
- **Database**: H2 in memoria, creato all'avvio e popolato con dati dimostrativi (30 specialità con 62 medici, pazienti,
  visite, referti, 30 giorni di misurazioni). Per la produzione basta cambiare la sezione `spring.datasource` (es. PostgreSQL).

## Requisiti

- Java 17 o superiore e Maven 3.9+
- Node.js 20 o superiore

## Avvio

In due terminali separati:

```bash
# 1. Backend (http://localhost:8080)
cd backend
mvn spring-boot:run
```

```bash
# 2. Frontend (http://localhost:5173)
cd frontend
npm install
npm run dev
```

Poi aprire **http://localhost:5173**.

## Account dimostrativi

| Ruolo | Email | Password |
|---|---|---|
| Paziente (iperteso in monitoraggio) | `mario.rossi@example.com` | `Paziente2026!` |
| Paziente | `anna.bianchi@example.com` | `Paziente2026!` |
| Paziente | `paolo.verdi@example.com` | `Paziente2026!` |
| Cardiologa | `elena.ferri@centromedico.example` | `Medico2026!` |
| Diabetologo | `marco.bellini@centromedico.example` | `Medico2026!` |
| Dermatologa | `giulia.santoro@centromedico.example` | `Medico2026!` |
| Medicina generale | `luca.moretti@centromedico.example` | `Medico2026!` |
| Ortopedico | `andrea.gallo@centromedico.example` | `Medico2026!` |

Gli altri medici del centro (62 in tutto, almeno due per ciascuna delle 30 specialità, dalla pediatria alla psichiatria)
usano la stessa password `Medico2026!` e un'email nel formato `nome.cognome@centromedico.example`,
ad esempio `valentina.amato@centromedico.example` (psichiatra).

Sono dati di fantasia, validi solo nell'ambiente di sviluppo. Le date sono calcolate rispetto al giorno di avvio,
quindi l'agenda e il diario risultano sempre aggiornati.

## Documentazione delle API

Con il backend avviato:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- Specifica OpenAPI: http://localhost:8080/v3/api-docs (JSON) e http://localhost:8080/v3/api-docs.yaml (YAML)
- Copia esportata della specifica ed elenco completo degli endpoint: [`docs/api`](docs/api)

Per provare gli endpoint protetti: eseguire `POST /api/auth/login`, copiare il `token` restituito e incollarlo
nel pulsante **Authorize**.

| Gruppo | Endpoint principali |
|---|---|
| Autenticazione | `POST /api/auth/login`, `POST /api/auth/registrazione`, `GET /api/auth/me` |
| Catalogo | `GET /api/specializzazioni`, `GET /api/medici`, `GET /api/medici/{id}/fasce-libere`, `GET /api/parametri` |
| Paziente | `GET/POST /api/paziente/appuntamenti`, `POST /api/paziente/appuntamenti/{id}/annulla`, `GET /api/paziente/referti`, `GET/POST /api/paziente/misurazioni`, `GET /api/paziente/soglie` |
| Medico | `GET /api/medico/riepilogo`, `GET /api/medico/agenda`, `GET/POST/DELETE /api/medico/fasce`, `POST /api/medico/appuntamenti/{id}/referto`, `GET /api/medico/pazienti/...`, `GET/PUT /api/medico/pazienti/{id}/soglie`, `GET /api/medico/avvisi` |

## Test

```bash
cd backend
mvn test
```

- `RegoleDominioTest` – test unitari delle regole di business (prenotazione, annullamento entro 24 ore, emissione del referto, soglie).
- `ApiIntegrazioneTest` – test di integrazione delle API: autenticazione e ruoli, prenotazione e conflitti, avvisi fuori soglia,
  riservatezza dei dati tra medici, emissione dei referti, aggiornamento delle soglie, documentazione OpenAPI.

Oltre ai 19 test automatici, la cartella [`docs/collaudo`](docs/collaudo) contiene due script Python di collaudo
end-to-end (66 verifiche sui flussi completi e un test di 12 prenotazioni simultanee) con i relativi esiti.

## Documentazione di progetto

La cartella [`docs`](docs) raccoglie i materiali di progetto: diagrammi UML (casi d'uso, classi, sequenza),
schema ER e architettura, schema SQL del database, specifica OpenAPI, esiti del collaudo e schermate dell'applicazione.

## Scelte progettuali principali

- **Ereditarietà e polimorfismo**: `Utente` è astratta; `Paziente` e `Medico` definiscono il proprio ruolo e
  `Medico` ridefinisce il nome mostrato aggiungendo il titolo. Anche le eccezioni applicative condividono una classe base
  che dichiara lo stato HTTP, così un unico gestore degli errori serve tutti i casi.
- **Modello di dominio ricco**: le regole (fascia già prenotata, annullamento entro 24 ore, referto solo a visita iniziata)
  sono metodi delle entità, non sparse nei controller.
- **Pattern Observer**: la registrazione di una misurazione pubblica un evento; il componente `ControlloSoglie` lo riceve e
  genera gli avvisi, senza che il servizio delle misurazioni conosca questa logica.
- **Concorrenza**: la fascia oraria ha un campo `@Version` (locking ottimistico): due prenotazioni contemporanee della
  stessa fascia non possono riuscire entrambe.
- **Riservatezza (GDPR)**: un medico vede i dati di un paziente solo se c'è una relazione di cura (almeno una visita);
  in caso contrario l'API risponde 404, senza rivelare che il paziente esiste. Password cifrate con BCrypt.

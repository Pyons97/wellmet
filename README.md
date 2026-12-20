# WellMet – Centro Medico Polispecialistico

Applicazione web full-stack basata su API REST per un centro medico polispecialistico privato, di fantasia.
WellMet accompagna il paziente lungo tutto il percorso di cura:

**prenotazione → visita → referto online → monitoraggio della salute da casa**

Project Work del corso di laurea in Informatica per le Aziende Digitali (L-31) – Tema 1 *La digitalizzazione dell'impresa*,
traccia PW 16 *Sviluppo di una applicazione full-stack API-based per un'organizzazione del settore sanitario*.

> **Per provare l'applicazione** sul proprio computer basta seguire la [guida all'avvio](#guida-allavvio):
> servono solo Java e Node.js, e in circa dieci minuti l'applicazione è pronta con dati dimostrativi già caricati.

## Guida all'avvio

### 1. Cosa serve

| Programma | Versione | Dove scaricarlo | Come verificare la versione |
|---|---|---|---|
| Java (JDK) | dalla 17 alla 25 | [Eclipse Temurin](https://adoptium.net/temurin/releases/), pacchetto JDK | `java -version` |
| Node.js | 22.12 o successiva (oppure 20.19 o successiva della serie 20) | [nodejs.org](https://nodejs.org/it/download), versione LTS | `node -v` |

- **Maven non va installato**: il progetto include il *Maven Wrapper* (`mvnw`), che al primo avvio scarica da solo
  la versione di Maven corretta.
- Il primo avvio richiede una **connessione a Internet**, per scaricare Maven e le librerie del progetto.
- Dopo aver installato Java o Node.js **chiudere e riaprire il terminale**, così i nuovi comandi vengono riconosciuti.

### 2. Scaricare il progetto

- **Con Git**: `git clone https://github.com/Pyons97/wellmet.git`
- **Senza Git**: nella pagina GitHub del progetto premere **Code → Download ZIP** ed estrarre l'archivio.

La *cartella del progetto* citata nei passi seguenti è quella che contiene `backend` e `frontend`: si chiama `wellmet`
se scaricata con Git, `wellmet-main` se scaricata come ZIP.

### 3. Avviare il backend (primo terminale)

Aprire un terminale nella cartella del progetto ed eseguire:

```powershell
# Windows (PowerShell o Prompt dei comandi)
cd backend
.\mvnw.cmd spring-boot:run
```

```bash
# macOS e Linux
cd backend
./mvnw spring-boot:run
```

Il primo avvio richiede qualche minuto. Il backend è pronto quando il terminale smette di scorrere e le ultime righe
sono due avvisi `WARN` di SpringDoc, simili a questo:

```
... WARN ... SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, ...
```

Non sono errori: ricordano soltanto che la documentazione delle API è attiva, e si possono ignorare.

Lasciare aperto il terminale: chiudendolo si ferma anche il backend.

### 4. Avviare il frontend (secondo terminale)

Aprire un secondo terminale, sempre nella cartella del progetto, ed eseguire:

```bash
cd frontend
npm install
npm run dev
```

`npm install` serve solo la prima volta. Il frontend è pronto quando compare `Local: http://localhost:5173/`.

### 5. Aprire l'applicazione

Aprire **http://localhost:5173** nel browser. Nella pagina di accesso tre pulsanti compilano email e password degli
account dimostrativi (Mario Rossi, paziente; Dott.ssa Elena Ferri, cardiologa; Dott. Marco Bellini, diabetologo):
basta sceglierne uno e premere **Accedi**. Tutti gli altri account sono elencati in [Account dimostrativi](#account-dimostrativi).

La documentazione interattiva delle API (Swagger UI) è su **http://localhost:8080/swagger-ui.html**.

### 6. Cosa provare in cinque minuti

1. Accedere come **Mario Rossi**: la home riassume la prossima visita, gli ultimi referti e gli ultimi valori registrati.
2. **Prenota una visita**: scegliere specialità, medico, giorno e orario, poi confermare. In **I miei appuntamenti**
   la visita si può annullare online fino a 24 ore prima.
3. **I miei referti**: aprire un referto e stamparlo o salvarlo in PDF.
4. **Diario della salute**: registrare una pressione alta, ad esempio 165/100. Il valore viene segnalato fuori soglia.
5. Uscire e accedere come **Dott.ssa Elena Ferri**:
   - in **Avvisi** compare la misurazione appena registrata da Mario Rossi;
   - nell'**Agenda** le visite già svolte e ancora da refertare hanno il pulsante **Scrivi referto** (con **← Precedente**
     si vedono anche quelle della settimana prima);
   - in **I miei pazienti** la scheda di Mario Rossi mostra l'andamento dei parametri e permette di cambiare le soglie di allerta.

### 7. Fermare l'applicazione

Premere `Ctrl+C` in ciascuno dei due terminali. Il database è in memoria: a ogni riavvio del backend i dati tornano
quelli dimostrativi e le modifiche fatte durante la prova si perdono.

### Problemi comuni

| Problema | Soluzione |
|---|---|
| `java` o `node` non è riconosciuto come comando, oppure manca `JAVA_HOME` | Installare il programma (punto 1) e riaprire il terminale. Per Java serve un JDK: l'installazione di Temurin su Windows può impostare `JAVA_HOME` da sola (opzione *Set JAVA_HOME variable*). |
| In PowerShell il comando `mvnw.cmd` non viene trovato | Scriverlo con `.\` davanti: `.\mvnw.cmd spring-boot:run`. |
| Su macOS o Linux compare `./mvnw: Permission denied` | Eseguire una volta `chmod +x mvnw` nella cartella `backend`. |
| Con Java 25, all'avvio del backend compaiono alcune righe `WARNING` su `sun.misc.Unsafe` | Sono avvisi di Maven, non errori: si possono ignorare, l'avvio prosegue normalmente. |
| `Port 8080 was already in use` | La porta è occupata da un altro programma o da un backend già avviato: chiuderlo e riprovare. |
| L'accesso viene rifiutato subito dopo l'avvio | Il backend sta ancora caricando i dati: attendere che compaiano gli avvisi `WARN` di SpringDoc (punto 3) e riprovare. |
| L'applicazione mostra «Impossibile contattare il server» | Il backend non è avviato, sta ancora partendo o si è fermato: controllare il primo terminale. |
| In PowerShell `npm` si ferma con «L'esecuzione di script è disabilitata nel sistema in uso» | Scrivere `npm.cmd` al posto di `npm` (`npm.cmd install`, poi `npm.cmd run dev`) oppure usare il Prompt dei comandi. |
| Altri errori durante `npm install` o `npm run dev` | Verificare con `node -v` di avere Node.js 22.12 o successivo (oppure 20.19 o successivo della serie 20). |
| La porta 5173 è occupata | Il frontend sceglie da solo la porta successiva: usare l'indirizzo mostrato nel terminale. |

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
ad esempio `valentina.amato@centromedico.example` (psichiatra). Dalla pagina di accesso ci si può anche registrare
come nuovo paziente.

Sono dati di fantasia, validi solo nell'ambiente di sviluppo. Le date sono calcolate rispetto al giorno di avvio,
quindi l'agenda e il diario risultano sempre aggiornati.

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
  - `security` – configurazione della sicurezza, emissione dei token e risposte 401/403 nello stesso formato *Problem Details*.
- **Frontend** (`frontend/`): React 19 con React Router e Chart.js, costruito con Vite. In sviluppo le chiamate a `/api`
  sono inoltrate al backend.
- **Database**: H2 in memoria, creato all'avvio e popolato con dati dimostrativi (30 specialità con 62 medici, pazienti,
  visite, referti, 30 giorni di misurazioni). Per la produzione si può passare
  a un altro database relazionale, ad esempio PostgreSQL, aggiungendone il driver e cambiando la configurazione,
  senza modificare il codice Java.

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
./mvnw test          # su Windows: .\mvnw.cmd test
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

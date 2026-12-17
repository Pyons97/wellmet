# Documentazione di WellMet

Materiali di progetto e di collaudo della piattaforma WellMet per un centro medico polispecialistico.

| Cartella | Contenuto |
|---|---|
| [`diagrammi/`](diagrammi) | Diagrammi UML, schema ER e architettura (SVG vettoriale e PNG) |
| [`database/`](database) | Schema SQL del database generato dalle entità JPA |
| [`api/`](api) | Specifica OpenAPI 3.1 (JSON e YAML) ed elenco degli endpoint |
| [`collaudo/`](collaudo) | Test automatici, script di collaudo delle API e loro esiti |
| [`screenshot/`](screenshot) | Schermate dell'applicazione e di Swagger UI |

## Diagrammi

| File | Diagramma |
|---|---|
| `01-casi-d-uso` | Casi d'uso del paziente e del medico, con le relazioni `include` ed `extend` |
| `02-architettura` | Architettura a tre livelli: SPA React, API REST Spring Boot, database |
| `03-classi-dominio` | Diagramma delle classi del dominio: ereditarietà di `Utente`, associazioni e molteplicità |
| `04-schema-er` | Schema entità-relazioni delle 10 tabelle, con chiavi e cardinalità |
| `05-sequenza-prenotazione` | Sequenza della prenotazione di una visita, con il controllo di concorrenza |
| `06-sequenza-misurazione-avviso` | Sequenza di una misurazione fuori soglia e dell'avviso al medico (pattern Observer) |

## Schermate

Catturate con i dati dimostrativi, a 1440×900 px (desktop) e 390×844 px (mobile).

| File | Pagina |
|---|---|
| `01-accesso` | Pagina di accesso con gli account dimostrativi |
| `02-registrazione` | Modulo di registrazione di un nuovo paziente |
| `03-registrazione-errore-validazione` | Errore di validazione restituito dal backend (codice fiscale non valido) |
| `04-paziente-home` | Home del paziente: prossima visita, ultimi referti, ultimi valori |
| `05-paziente-prenota` | Prenotazione guidata: ricerca della specialità, medico, giorno e orario |
| `06-paziente-prenotazione-confermata` | Conferma della prenotazione |
| `07-paziente-appuntamenti` | Elenco degli appuntamenti in programma |
| `08-paziente-annullamento` | Finestra di conferma dell'annullamento |
| `09-paziente-referto` | Referto di visita, stampabile o salvabile in PDF |
| `10-paziente-referti` | Archivio dei referti |
| `11-paziente-diario` | Diario della salute: grafico con le soglie e registrazione di un valore |
| `12-medico-home` | Home del medico: visite di oggi, avvisi da leggere, indicatori |
| `13-medico-agenda` | Agenda settimanale delle visite |
| `14-medico-referto` | Compilazione del referto a fine visita |
| `15-medico-disponibilita` | Apertura e gestione delle fasce orarie prenotabili |
| `16-medico-pazienti` | Elenco dei pazienti in cura, ordinati per avvisi da leggere |
| `17-medico-scheda-andamento` | Scheda paziente: andamento dei parametri di salute |
| `18-medico-scheda-soglie` | Scheda paziente: soglie di allerta personalizzate |
| `19-medico-avvisi` | Avvisi per i valori fuori soglia |
| `20-mobile-home` | Home del paziente da smartphone |
| `21-mobile-diario` | Diario della salute da smartphone |
| `22-swagger-ui` | Swagger UI: elenco degli endpoint per gruppo |
| `23-swagger-prenotazione` | Swagger UI: dettaglio di `POST /api/paziente/appuntamenti` con le risposte di errore |
| `24-swagger-esecuzione` | Swagger UI: esecuzione autenticata di `GET /api/paziente/referti` |

# Collaudo di WellMet

Il collaudo è stato svolto su tre livelli. Tutti gli esiti riportati qui sono stati ottenuti il 17/12/2026
sulla versione pubblicata nel repository.

| Livello | Strumento | Cosa verifica | Esito |
|---|---|---|---|
| Test automatici | JUnit 5, MockMvc (`./mvnw test`) | Regole di dominio e API, con l'applicazione Spring completa | 19/19 superati |
| Collaudo end-to-end delle API | [`collaudo_api.py`](collaudo_api.py) | I flussi completi chiamando le API come il frontend, casi di errore compresi | 66/66 verifiche superate |
| Collaudo della concorrenza | [`collaudo_concorrenza.py`](collaudo_concorrenza.py) | 12 prenotazioni simultanee della stessa fascia oraria | 1 riuscita, 11 rifiutate con 409 |
| Collaudo funzionale dell'interfaccia | Browser (desktop e mobile) | Le pagine di paziente e medico, con le schermate in [`../screenshot`](../screenshot) | Superato |

## 1. Test automatici

Il dettaglio dei 19 casi di test, con il loro esito, è in [`test-automatici.md`](test-automatici.md).

```bash
cd backend
./mvnw test          # su Windows: .\mvnw.cmd test
```

## 2. Collaudo end-to-end delle API

Lo script esegue 66 verifiche raggruppate per area:

- **Registrazione e accesso**: dati non validi (400 con il dettaglio dei campi), email e codice fiscale già usati (409),
  data di nascita futura, login con email in maiuscolo, credenziali errate (401 con messaggio generico), token manomesso.
- **Catalogo**: specialità, filtro dei medici, fasce libere (solo future e non prenotate), date non valide o invertite.
- **Prenotazione e annullamento**: prenotazione riuscita, fascia già occupata, visite sovrapposte, fascia inesistente,
  JSON malformato, annullamento di un appuntamento altrui (404), regola delle 24 ore, doppio annullamento.
- **Disponibilità del medico**: apertura di fasce da 20 minuti, fasce sovrapposte saltate, orari già coperti (409),
  date passate, ora di fine precedente all'inizio, durata troppo breve, eliminazione di fasce libere, prenotate o altrui.
- **Referti**: referto per una visita futura (409), sull'appuntamento di un altro medico (404), senza diagnosi (400);
  il paziente apre il proprio referto ma non quelli degli altri.
- **Diario della salute**: misurazione valida, valori non plausibili, data futura, parametro inesistente, valore mancante,
  filtro per parametro.
- **Soglie e avvisi**: soglia con minimo maggiore del massimo, soglia solo massima, soglia di un paziente non in cura (404),
  avviso con messaggio chiaro per il medico curante, avviso altrui non modificabile, nessun avviso per i medici
  senza soglie impostate.
- **Riservatezza e ruoli**: un medico non vede i pazienti che non ha in cura, il paziente non entra nell'area medico
  e viceversa (403), le API senza token rispondono 401.

L'output completo è in [`esito-collaudo-api.txt`](esito-collaudo-api.txt).

## 3. Collaudo della concorrenza

Dodici pazienti provano a prenotare la stessa fascia oraria nello stesso istante. Il campo `@Version` della fascia
(locking ottimistico) garantisce che riesca una sola prenotazione: le altre ricevono `409 Conflict` con un messaggio
che invita a scegliere un altro orario. Output in [`esito-collaudo-concorrenza.txt`](esito-collaudo-concorrenza.txt).

## Come ripetere il collaudo

Gli script richiedono solo Python 3.10 o successivo, senza librerie esterne. Vanno eseguiti su un backend appena
avviato, perché registrano un nuovo paziente e prenotano alcune fasce dei dati dimostrativi. Prima di lanciarli
attendere che il terminale del backend smetta di scorrere: le ultime righe sono due avvisi `WARN` di SpringDoc.

```bash
cd backend && ./mvnw spring-boot:run     # in un primo terminale (su Windows: .\mvnw.cmd spring-boot:run)
python docs/collaudo/collaudo_api.py     # in un secondo terminale
```

Per ripetere un collaudo basta riavviare il backend: il database H2 in memoria riparte dai dati dimostrativi.

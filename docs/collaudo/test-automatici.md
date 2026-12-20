# Test automatici (JUnit 5)

Eseguiti con `mvn test` nella cartella `backend`. I test di dominio verificano le regole di business
sulle classi Java senza avviare Spring; i test di integrazione avviano l'intera applicazione (database
con dati dimostrativi incluso) e chiamano le API con MockMvc, eseguendo un vero login.

**Esito: 19 test superati su 19.**

## Test di unità sul modello di dominio (`RegoleDominioTest`)

| # | Caso di test | Metodo | Esito |
|---|---|---|---|
| 1 | La soglia segnala i valori sopra il massimo e sotto il minimo | `verificaSoglia` | superato |
| 2 | Non si può prenotare una fascia nel passato | `fasciaPassata` | superato |
| 3 | Una soglia richiede almeno un limite e un minimo inferiore al massimo | `sogliaNonValida` | superato |
| 4 | L'annullamento libera la fascia se fatto con almeno 24 ore di anticipo | `annullamentoInTempo` | superato |
| 5 | Il referto si emette solo dopo l'inizio della visita e la chiude | `emissioneReferto` | superato |
| 6 | L'annullamento a meno di 24 ore dalla visita è rifiutato | `annullamentoTardivo` | superato |
| 7 | Una fascia già prenotata non può essere prenotata una seconda volta | `fasciaGiaPrenotata` | superato |
| 8 | Il nome del medico include il titolo (override di getNomeCompleto) | `nomeMedicoConTitolo` | superato |
| 9 | I parametri riconoscono i valori fisiologicamente non plausibili | `valoriPlausibili` | superato |

## Test di integrazione sulle API REST (`ApiIntegrazioneTest`)

| # | Caso di test | Metodo | Esito |
|---|---|---|---|
| 1 | Autorizzazione ed errori: senza token o con token non valido 401, un paziente nell'area medico 403, un indirizzo inesistente 404, sempre in formato Problem Details | `autorizzazione` | superato |
| 2 | Documentazione OpenAPI pubblica, con le risposte di errore di ogni operazione | `documentazioneApi` | superato |
| 3 | Referto: il medico chiude la visita svolta e il paziente lo trova tra i suoi referti | `emissioneReferto` | superato |
| 4 | Soglie: il medico le aggiorna e il paziente le vede come obiettivi; un parametro ripetuto è rifiutato | `aggiornamentoSoglie` | superato |
| 5 | Login: credenziali corrette restituiscono un token, quelle errate 401 | `login` | superato |
| 6 | Riservatezza: un medico non vede i dati di un paziente che non ha in cura | `relazioneDiCura` | superato |
| 7 | Registrazione di un nuovo paziente, rifiuto di un'email già usata e di una password troppo lunga | `registrazione` | superato |
| 8 | Monitoraggio: una misurazione fuori soglia genera un avviso per il medico curante | `avvisoFuoriSoglia` | superato |
| 9 | Prenotazione: la fascia diventa occupata e non può essere prenotata da un altro paziente | `prenotazione` | superato |
| 10 | Monitoraggio: un valore non plausibile viene rifiutato | `valoreNonPlausibile` | superato |

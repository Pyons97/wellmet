"""Collaudo end-to-end delle API WellMet contro il backend avviato su localhost:8080."""
import json
import sys
import urllib.request
import urllib.error
from datetime import date, datetime, timedelta

BASE = "http://localhost:8080/api"
risultati = []


def chiama(metodo, percorso, corpo=None, token=None, grezzo=None):
    dati = grezzo if grezzo is not None else (json.dumps(corpo).encode() if corpo is not None else None)
    req = urllib.request.Request(BASE + percorso, data=dati, method=metodo)
    if dati is not None:
        req.add_header("Content-Type", "application/json")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req) as r:
            testo = r.read().decode()
            return r.status, (json.loads(testo) if testo else None)
    except urllib.error.HTTPError as e:
        testo = e.read().decode()
        try:
            return e.code, json.loads(testo) if testo else None
        except ValueError:
            return e.code, testo


def verifica(nome, condizione, dettaglio=""):
    risultati.append((nome, bool(condizione)))
    print(("OK   " if condizione else "FAIL ") + nome + ("" if condizione else f"  -> {dettaglio}"))


def login(email, pwd):
    s, b = chiama("POST", "/auth/login", {"email": email, "password": pwd})
    assert s == 200, (email, s, b)
    return b["token"]


# ------------------------------------------------------------ autenticazione e registrazione
s, b = chiama("POST", "/auth/registrazione", {"nome": "Giada", "cognome": "Conti", "email": "giada.conti@example.com",
                                              "password": "corta", "codiceFiscale": "XXX", "dataNascita": "1999-05-05"})
verifica("Registrazione con dati non validi -> 400 con dettaglio dei campi",
         s == 400 and "codiceFiscale" in b.get("errori", {}) and "password" in b.get("errori", {}), (s, b))

nuova = {"nome": "Giada", "cognome": "Conti", "email": "giada.conti@example.com", "password": "Password2026",
         "codiceFiscale": "CNTGDI99E45F205Y", "dataNascita": "1999-05-05", "telefono": "+39 320 0000000"}
s, b = chiama("POST", "/auth/registrazione", nuova)
verifica("Registrazione valida -> 201 e token", s == 201 and b.get("token"), (s, b))
tok_giada = b["token"]
s, b = chiama("POST", "/auth/registrazione", {**nuova, "codiceFiscale": "CNTGDI99E45F205Z"})
verifica("Email già registrata -> 409", s == 409, (s, b))
s, b = chiama("POST", "/auth/registrazione", {**nuova, "email": "altra@example.com"})
verifica("Codice fiscale già registrato -> 409", s == 409, (s, b))
s, b = chiama("POST", "/auth/registrazione", {**nuova, "email": "futuro@example.com", "codiceFiscale": "CNTGDI99E45F205W",
                                              "dataNascita": (date.today() + timedelta(days=3)).isoformat()})
verifica("Data di nascita futura -> 400", s == 400, (s, b))

s, b = chiama("POST", "/auth/login", {"email": "GIADA.CONTI@example.com", "password": "Password2026"})
verifica("Login con email in maiuscolo funziona", s == 200, (s, b))
s, b = chiama("POST", "/auth/login", {"email": "nessuno@example.com", "password": "x"})
verifica("Login utente inesistente -> 401 con messaggio generico", s == 401 and b["detail"] == "Email o password non corretti", (s, b))
s, b = chiama("GET", "/auth/me", token=tok_giada + "manomesso")
verifica("Token manomesso -> 401", s == 401, s)
s, b = chiama("GET", "/auth/me", token=tok_giada)
verifica("Profilo /auth/me", s == 200 and b["ruolo"] == "PAZIENTE" and b["nomeCompleto"] == "Giada Conti", b)

tok_rossi = login("mario.rossi@example.com", "Paziente2026!")
tok_bianchi = login("anna.bianchi@example.com", "Paziente2026!")
tok_ferri = login("elena.ferri@centromedico.example", "Medico2026!")
tok_gallo = login("andrea.gallo@centromedico.example", "Medico2026!")
tok_moretti = login("luca.moretti@centromedico.example", "Medico2026!")

# ------------------------------------------------------------ catalogo
s, spec = chiama("GET", "/specializzazioni", token=tok_giada)
verifica("Elenco delle 30 specialità in ordine alfabetico",
         s == 200 and len(spec) == 30 and [x["nome"] for x in spec] == sorted(x["nome"] for x in spec), spec)
derma = next(x for x in spec if x["nome"] == "Dermatologia")
s, medici = chiama("GET", f"/medici?specializzazioneId={derma['id']}", token=tok_giada)
verifica("Filtro medici per specialità: solo dermatologi, ordinati per cognome",
         s == 200 and [m["nomeCompleto"] for m in medici] == ["Dott. Riccardo Greco", "Dott.ssa Giulia Santoro"]
         and all(m["specializzazione"] == "Dermatologia" for m in medici), medici)
santoro = next(m["id"] for m in medici if "Santoro" in m["nomeCompleto"])
s, tutti = chiama("GET", "/medici", token=tok_giada)
ferri_id = next(m["id"] for m in tutti if "Ferri" in m["nomeCompleto"])
moretti_id = next(m["id"] for m in tutti if "Moretti" in m["nomeCompleto"])
s, b = chiama("GET", "/medici/9999/fasce-libere", token=tok_giada)
verifica("Fasce di un medico inesistente -> 404", s == 404, (s, b))
s, b = chiama("GET", f"/medici/{santoro}/fasce-libere?dal=2026-12-20&al=2026-12-10", token=tok_giada)
verifica("Intervallo di date invertito -> 400", s == 400, (s, b))
s, b = chiama("GET", f"/medici/{santoro}/fasce-libere?dal=domani", token=tok_giada)
verifica("Data in formato errato -> 400", s == 400, (s, b))
s, fasce = chiama("GET", f"/medici/{santoro}/fasce-libere", token=tok_giada)
adesso = datetime.now()
verifica("Fasce libere solo future e non prenotate",
         s == 200 and fasce and all(datetime.fromisoformat(f["inizio"]) > adesso and not f["prenotata"] for f in fasce), fasce[:2])
s, par = chiama("GET", "/parametri", token=tok_giada)
verifica("Elenco parametri monitorabili", s == 200 and len(par) == 7, par)

# ------------------------------------------------------------ prenotazione e annullamento
lontane = [f for f in fasce if datetime.fromisoformat(f["inizio"]) > adesso + timedelta(days=2)]
fascia = lontane[0]
s, app = chiama("POST", "/paziente/appuntamenti", {"fasciaId": fascia["id"], "motivo": "  Controllo nei  "}, tok_giada)
verifica("Prenotazione -> 201", s == 201 and app["stato"] == "PRENOTATO" and app["annullabile"], (s, app))
verifica("Motivo ripulito dagli spazi", app.get("motivo") == "Controllo nei", app.get("motivo"))
s, b = chiama("POST", "/paziente/appuntamenti", {"fasciaId": fascia["id"]}, tok_bianchi)
verifica("Stessa fascia prenotata da un altro paziente -> 409", s == 409, (s, b))

# Visita sovrapposta con un altro medico allo stesso orario
s, fasce_moretti = chiama("GET", f"/medici/{moretti_id}/fasce-libere", token=tok_giada)
sovrapposta = next((f for f in fasce_moretti if f["inizio"] < fascia["fine"] and f["fine"] > fascia["inizio"]), None)
if sovrapposta:
    s, b = chiama("POST", "/paziente/appuntamenti", {"fasciaId": sovrapposta["id"]}, tok_giada)
    verifica("Due visite sovrapposte per lo stesso paziente -> 409", s == 409 and "stesso orario" in b["detail"], (s, b))

s, b = chiama("POST", "/paziente/appuntamenti", {"fasciaId": 999999}, tok_giada)
verifica("Fascia inesistente -> 404", s == 404, (s, b))
s, b = chiama("POST", "/paziente/appuntamenti", {}, tok_giada)
verifica("Prenotazione senza fascia -> 400", s == 400, (s, b))
s, b = chiama("POST", "/paziente/appuntamenti", grezzo=b"{non json", token=tok_giada)
verifica("JSON malformato -> 400", s == 400, (s, b))

s, b = chiama("POST", f"/paziente/appuntamenti/{app['id']}/annulla", token=tok_bianchi)
verifica("Annullare l'appuntamento di un altro paziente -> 404", s == 404, (s, b))
s, b = chiama("POST", f"/paziente/appuntamenti/{app['id']}/annulla", token=tok_giada)
verifica("Annullamento con più di 24 ore di anticipo -> 200", s == 200 and b["stato"] == "ANNULLATO", (s, b))
s, fasce_dopo = chiama("GET", f"/medici/{santoro}/fasce-libere", token=tok_giada)
verifica("La fascia annullata torna libera", any(f["id"] == fascia["id"] for f in fasce_dopo))
s, b = chiama("POST", f"/paziente/appuntamenti/{app['id']}/annulla", token=tok_giada)
verifica("Annullare due volte -> 409", s == 409, (s, b))
s, b = chiama("POST", "/paziente/appuntamenti", {"fasciaId": fascia["id"]}, tok_giada)
verifica("Fascia annullata di nuovo prenotabile", s == 201, (s, b))

vicine = [f for f in fasce_dopo if datetime.fromisoformat(f["inizio"]) < adesso + timedelta(hours=24)]
if vicine:
    fascia_vicina = vicine[0]
else:
    # Di sera o nel fine settimana non ci sono fasce nelle prossime 24 ore: la Dott.ssa Ferri ne apre una
    # all'ora piena tra una e due ore da adesso, così la verifica si esegue a qualunque ora
    inizio = (adesso + timedelta(hours=2)).replace(minute=0, second=0, microsecond=0)
    fine = inizio + timedelta(minutes=30)
    s, aperte = chiama("POST", "/medico/fasce", {"data": inizio.date().isoformat(), "oraInizio": inizio.strftime("%H:%M"),
                                                 "oraFine": fine.strftime("%H:%M"), "durataMinuti": 30}, tok_ferri)
    fascia_vicina = aperte[0]
s, app2 = chiama("POST", "/paziente/appuntamenti", {"fasciaId": fascia_vicina["id"]}, tok_bianchi)
verifica("Prenotazione entro 24 ore -> non annullabile", s == 201 and not app2["annullabile"], (s, app2))
s, b = chiama("POST", f"/paziente/appuntamenti/{app2['id']}/annulla", token=tok_bianchi)
verifica("Annullamento a meno di 24 ore -> 409", s == 409 and "24 ore" in b["detail"], (s, b))

# ------------------------------------------------------------ misurazioni
s, b = chiama("POST", "/paziente/misurazioni", {"tipo": "PESO", "valore": 61.5, "note": "a digiuno"}, tok_giada)
verifica("Misurazione valida -> 201", s == 201 and b["valore"] == 61.5 and not b["fuoriSoglia"], (s, b))
s, b = chiama("POST", "/paziente/misurazioni", {"tipo": "PESO", "valore": 0.5}, tok_giada)
verifica("Valore non plausibile -> 400", s == 400 and "plausibile" in b["detail"], (s, b))
futuro = (datetime.now() + timedelta(hours=3)).isoformat(timespec="minutes")
s, b = chiama("POST", "/paziente/misurazioni", {"tipo": "PESO", "valore": 61, "rilevataIl": futuro}, tok_giada)
verifica("Data di rilevazione futura -> 400", s == 400, (s, b))
s, b = chiama("POST", "/paziente/misurazioni", {"tipo": "COLESTEROLO", "valore": 180}, tok_giada)
verifica("Tipo di parametro inesistente -> 400", s == 400, (s, b))
s, b = chiama("POST", "/paziente/misurazioni", {"tipo": "PESO"}, tok_giada)
verifica("Misurazione senza valore -> 400", s == 400, (s, b))
s, b = chiama("GET", "/paziente/misurazioni?tipo=PESO", token=tok_giada)
verifica("Diario filtrato per tipo", s == 200 and len(b) == 1 and b[0]["tipo"] == "PESO", b)

# ------------------------------------------------------------ area medico: disponibilità
giorno = date.today() + timedelta(days=30)
while giorno.weekday() >= 5:
    giorno += timedelta(days=1)
s, b = chiama("POST", "/medico/fasce", {"data": giorno.isoformat(), "oraInizio": "14:00", "oraFine": "15:00", "durataMinuti": 20}, tok_ferri)
verifica("Apertura di 3 fasce da 20 minuti -> 201", s == 201 and len(b) == 3, (s, b))
nuove = b
s, b = chiama("POST", "/medico/fasce", {"data": giorno.isoformat(), "oraInizio": "14:00", "oraFine": "16:00", "durataMinuti": 20}, tok_ferri)
verifica("Fasce sovrapposte saltate: create solo le 3 nuove", s == 201 and len(b) == 3, (s, b))
s, b = chiama("POST", "/medico/fasce", {"data": giorno.isoformat(), "oraInizio": "14:00", "oraFine": "15:00", "durataMinuti": 20}, tok_ferri)
verifica("Orari tutti già coperti -> 409", s == 409, (s, b))
s, b = chiama("POST", "/medico/fasce", {"data": "2020-01-01", "oraInizio": "09:00", "oraFine": "10:00", "durataMinuti": 30}, tok_ferri)
verifica("Disponibilità in data passata -> 400", s == 400, (s, b))
s, b = chiama("POST", "/medico/fasce", {"data": giorno.isoformat(), "oraInizio": "12:00", "oraFine": "11:00", "durataMinuti": 30}, tok_ferri)
verifica("Ora di fine precedente all'inizio -> 400", s == 400, (s, b))
s, b = chiama("POST", "/medico/fasce", {"data": giorno.isoformat(), "oraInizio": "08:00", "oraFine": "09:00", "durataMinuti": 5}, tok_ferri)
verifica("Durata inferiore a 10 minuti -> 400", s == 400 and "durataMinuti" in b.get("errori", {}), (s, b))
s, b = chiama("DELETE", f"/medico/fasce/{nuove[0]['id']}", token=tok_gallo)
verifica("Eliminare la fascia di un altro medico -> 404", s == 404, (s, b))
s, b = chiama("DELETE", f"/medico/fasce/{nuove[0]['id']}", token=tok_ferri)
verifica("Eliminare una fascia libera -> 204", s == 204, (s, b))
s, b = chiama("DELETE", f"/medico/fasce/{fascia['id']}", token=tok_moretti)
verifica("Eliminare una fascia prenotata di un altro medico -> 404", s == 404, (s, b))

# Fascia prenotata del medico Ferri
s, agenda = chiama("GET", "/medico/agenda", token=tok_ferri)
futura = next(a for a in agenda if a["stato"] == "PRENOTATO" and datetime.fromisoformat(a["inizio"]) > adesso)
s, fasce_ferri = chiama("GET", "/medico/fasce", token=tok_ferri)
fascia_prenotata = next(f for f in fasce_ferri if f["inizio"] == futura["inizio"])
s, b = chiama("DELETE", f"/medico/fasce/{fascia_prenotata['id']}", token=tok_ferri)
verifica("Eliminare una fascia prenotata -> 409", s == 409, (s, b))
s, b = chiama("GET", "/medico/agenda?dal=2026-12-20&al=2026-12-01", token=tok_ferri)
verifica("Agenda con intervallo invertito -> 400", s == 400, (s, b))

# ------------------------------------------------------------ referti
s, b = chiama("POST", f"/medico/appuntamenti/{futura['id']}/referto", {"diagnosi": "Test"}, tok_ferri)
verifica("Referto per una visita futura -> 409", s == 409 and "non è ancora iniziata" in b["detail"], (s, b))
s, b = chiama("POST", f"/medico/appuntamenti/{futura['id']}/referto", {"diagnosi": "Test"}, tok_gallo)
verifica("Referto sull'appuntamento di un altro medico -> 404", s == 404, (s, b))
s, b = chiama("POST", f"/medico/appuntamenti/{futura['id']}/referto", {"diagnosi": "   "}, tok_ferri)
verifica("Referto senza diagnosi -> 400", s == 400, (s, b))
s, referti_rossi = chiama("GET", "/paziente/referti", token=tok_rossi)
s, b = chiama("GET", f"/paziente/referti/{referti_rossi[0]['id']}", token=tok_bianchi)
verifica("Un paziente non vede i referti di un altro -> 404", s == 404, (s, b))
s, b = chiama("GET", f"/paziente/referti/{referti_rossi[0]['id']}", token=tok_rossi)
verifica("Il paziente apre il proprio referto", s == 200 and b["paziente"] == "Mario Rossi", (s, b))

# ------------------------------------------------------------ soglie e avvisi
s, pazienti = chiama("GET", "/medico/pazienti", token=tok_ferri)
rossi_id = next(p["id"] for p in pazienti if p["cognome"] == "Rossi")
verifica("Pazienti ordinati per avvisi da leggere", pazienti[0]["cognome"] == "Rossi", [p["cognome"] for p in pazienti])
s, b = chiama("PUT", f"/medico/pazienti/{rossi_id}/soglie", [{"tipo": "PESO", "minimo": 90, "massimo": 80}], tok_ferri)
verifica("Soglia con minimo maggiore del massimo -> 400", s == 400, (s, b))
s, b = chiama("PUT", f"/medico/pazienti/{rossi_id}/soglie", [{"tipo": "PRESSIONE_SISTOLICA", "minimo": None, "massimo": None}], tok_ferri)
verifica("Rimuovere una soglia che ha generato avvisi -> 400", s == 400 and "avvisi" in b["detail"], (s, b))
s, b = chiama("PUT", f"/medico/pazienti/{rossi_id}/soglie", [{"tipo": "PESO", "minimo": None, "massimo": 90}], tok_ferri)
verifica("Nuova soglia solo massima", s == 200 and any(x["tipo"] == "PESO" and x["massimo"] == 90 for x in b), (s, b))
s, b = chiama("PUT", f"/medico/pazienti/{rossi_id}/soglie", [{"tipo": "PESO", "minimo": None, "massimo": None}], tok_ferri)
verifica("Rimozione di una soglia senza avvisi", s == 200 and not any(x["tipo"] == "PESO" for x in b), (s, b))
s, b = chiama("GET", f"/medico/pazienti/{rossi_id}/soglie", token=tok_gallo)
verifica("Soglie di un paziente non in cura -> 404", s == 404, (s, b))

s, b = chiama("POST", "/paziente/misurazioni", {"tipo": "FREQUENZA_CARDIACA", "valore": 42}, tok_rossi)
verifica("Valore sotto la soglia minima -> fuori soglia", s == 201 and b["fuoriSoglia"], (s, b))
s, avvisi = chiama("GET", "/medico/avvisi?soloNonLetti=true", token=tok_ferri)
verifica("Avviso generato con messaggio chiaro", "sotto il limite minimo di 50 bpm" in avvisi[0]["messaggio"], avvisi[0])
s, b = chiama("POST", f"/medico/avvisi/{avvisi[0]['id']}/letto", token=tok_gallo)
verifica("Segnare l'avviso di un altro medico -> 404", s == 404, (s, b))
s, b = chiama("POST", f"/medico/avvisi/{avvisi[0]['id']}/letto", token=tok_ferri)
verifica("Avviso segnato come letto", s == 200 and b["letto"], (s, b))
s, b = chiama("GET", "/medico/avvisi?soloNonLetti=true", token=tok_moretti)
verifica("Un medico senza soglie non riceve avvisi", s == 200 and b == [], b)

# ------------------------------------------------------------ autorizzazioni per ruolo
s, _ = chiama("GET", "/medico/riepilogo", token=tok_giada)
verifica("Paziente sull'area medico -> 403", s == 403, s)
s, _ = chiama("POST", "/paziente/misurazioni", {"tipo": "PESO", "valore": 70}, tok_ferri)
verifica("Medico sull'area paziente -> 403", s == 403, s)
s, _ = chiama("GET", "/specializzazioni")
verifica("Catalogo senza token -> 401", s == 401, s)

ok = sum(1 for _, r in risultati if r)
print(f"\n{ok}/{len(risultati)} verifiche superate")
sys.exit(0 if ok == len(risultati) else 1)

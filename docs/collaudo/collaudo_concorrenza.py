"""Collaudo della concorrenza: 12 pazienti prenotano la stessa fascia oraria nello stesso istante.

Deve riuscire esattamente una prenotazione (HTTP 201) e le altre 11 devono essere rifiutate con
HTTP 409, grazie al controllo di versione (optimistic locking) sulla fascia oraria.
Va eseguito su un backend appena avviato: python collaudo_concorrenza.py
"""
import json
import sys
import threading
import urllib.error
import urllib.request

BASE = "http://localhost:8080/api"


def chiama(metodo, percorso, corpo=None, token=None):
    req = urllib.request.Request(BASE + percorso, data=json.dumps(corpo).encode() if corpo is not None else None, method=metodo)
    req.add_header("Content-Type", "application/json")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req) as r:
            return r.status, json.loads(r.read().decode() or "null")
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read().decode() or "null")


lettere = "ABCDEFGHIJKL"
token = []
for i, l in enumerate(lettere):
    cf = f"TSTPZN90A0{i % 10}F205{l}"
    s, b = chiama("POST", "/auth/registrazione", {
        "nome": "Test", "cognome": f"Concorrenza{l}", "email": f"concorrenza{i}@example.com", "password": "Password2026",
        "codiceFiscale": cf, "dataNascita": "1990-01-01"})
    assert s == 201, (s, b)
    token.append(b["token"])

s, medici = chiama("GET", "/medici", token=token[0])
gallo = next(m["id"] for m in medici if "Gallo" in m["nomeCompleto"])
s, fasce = chiama("GET", f"/medici/{gallo}/fasce-libere", token=token[0])
fascia = fasce[-1]["id"]

esiti = []
partenza = threading.Barrier(len(token))


def prenota(t):
    partenza.wait()
    esiti.append(chiama("POST", "/paziente/appuntamenti", {"fasciaId": fascia}, t))


thread = [threading.Thread(target=prenota, args=(t,)) for t in token]
for th in thread:
    th.start()
for th in thread:
    th.join()

codici = sorted(s for s, _ in esiti)
print("Codici HTTP:", codici)
print("Messaggi di rifiuto:", sorted({b["detail"] for s, b in esiti if s != 201}))
print("OK: una sola prenotazione riuscita" if codici.count(201) == 1 and codici.count(409) == len(token) - 1
      else "FAIL: risultato inatteso")
sys.exit(0 if codici.count(201) == 1 and codici.count(409) == len(token) - 1 else 1)

// Client HTTP verso le API REST di WellMet.
// Aggiunge il token JWT a ogni richiesta e trasforma le risposte di errore
// (formato "Problem Details") in eccezioni con un messaggio leggibile.

const CHIAVE_TOKEN = 'wellmet.token'

export class ErroreApi extends Error {
  constructor(messaggio, stato, errori) {
    super(messaggio)
    this.stato = stato
    this.errori = errori ?? {}
  }
}

let suSessioneScaduta = () => {}

/** Registra la funzione da chiamare quando il server risponde 401 (token scaduto o non valido). */
export function impostaGestoreSessioneScaduta(funzione) {
  suSessioneScaduta = funzione
}

export const token = {
  leggi: () => sessionStorage.getItem(CHIAVE_TOKEN),
  salva: (valore) => sessionStorage.setItem(CHIAVE_TOKEN, valore),
  cancella: () => sessionStorage.removeItem(CHIAVE_TOKEN),
}

const SERVER_NON_RAGGIUNGIBILE = 'Impossibile contattare il server: controlla che il backend sia avviato'

const MESSAGGI_PER_STATO = {
  400: 'Dati non validi',
  401: 'Sessione scaduta: accedi di nuovo',
  403: 'Non hai i permessi per questa operazione',
  404: 'Elemento non trovato',
  409: 'Operazione non consentita',
  500: 'Errore del server: riprova tra qualche istante',
  // Risposte del proxy quando il backend è spento o non risponde
  502: SERVER_NON_RAGGIUNGIBILE,
  503: SERVER_NON_RAGGIUNGIBILE,
  504: SERVER_NON_RAGGIUNGIBILE,
}

export async function chiamaApi(percorso, { metodo = 'GET', corpo } = {}) {
  const intestazioni = {}
  if (corpo !== undefined) intestazioni['Content-Type'] = 'application/json'
  const t = token.leggi()
  if (t) intestazioni.Authorization = `Bearer ${t}`

  let risposta
  try {
    risposta = await fetch(`/api${percorso}`, {
      method: metodo,
      headers: intestazioni,
      body: corpo !== undefined ? JSON.stringify(corpo) : undefined,
    })
  } catch {
    throw new ErroreApi(SERVER_NON_RAGGIUNGIBILE, 0)
  }

  if (risposta.status === 204) return null
  const dati = await risposta.json().catch(() => null)

  if (!risposta.ok) {
    if (risposta.status === 401 && percorso !== '/auth/login') suSessioneScaduta()
    // Se più campi non sono validi il messaggio li elenca tutti, così l'utente li corregge in una volta
    const messaggiCampi = [...new Set(Object.values(dati?.errori ?? {}))]
    const messaggio = messaggiCampi.length > 1
      ? messaggiCampi.join('. ')
      : dati?.detail || MESSAGGI_PER_STATO[risposta.status] || 'Errore imprevisto'
    throw new ErroreApi(messaggio, risposta.status, dati?.errori)
  }
  return dati
}

export const api = {
  get: (percorso) => chiamaApi(percorso),
  post: (percorso, corpo = {}) => chiamaApi(percorso, { metodo: 'POST', corpo }),
  put: (percorso, corpo) => chiamaApi(percorso, { metodo: 'PUT', corpo }),
  delete: (percorso) => chiamaApi(percorso, { metodo: 'DELETE' }),
}

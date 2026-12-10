import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import { api, impostaGestoreSessioneScaduta, token } from './api.js'

// Contesto React con l'utente autenticato: qualsiasi componente può sapere chi è collegato
// e con quale ruolo, senza passare i dati di componente in componente.
const ContestoSessione = createContext(null)

export function SessioneProvider({ children }) {
  const [utente, setUtente] = useState(null)
  const [pronta, setPronta] = useState(false)

  const esci = useCallback(() => {
    token.cancella()
    setUtente(null)
  }, [])

  // All'avvio, se c'è un token salvato, recupera il profilo dal server
  useEffect(() => {
    impostaGestoreSessioneScaduta(esci)
    if (!token.leggi()) {
      setPronta(true)
      return
    }
    api.get('/auth/me')
      .then(setUtente)
      .catch(esci)
      .finally(() => setPronta(true))
  }, [esci])

  const accedi = async (email, password) => {
    const risposta = await api.post('/auth/login', { email, password })
    token.salva(risposta.token)
    setUtente(risposta.utente)
    return risposta.utente
  }

  const registrati = async (dati) => {
    const risposta = await api.post('/auth/registrazione', dati)
    token.salva(risposta.token)
    setUtente(risposta.utente)
    return risposta.utente
  }

  return (
    <ContestoSessione.Provider value={{ utente, pronta, accedi, registrati, esci }}>
      {children}
    </ContestoSessione.Provider>
  )
}

export const useSessione = () => useContext(ContestoSessione)

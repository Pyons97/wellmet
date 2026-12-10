import { useCallback, useEffect, useState } from 'react'
import { api } from './api.js'

/**
 * Carica dati da un endpoint GET e li tiene aggiornati quando cambia il percorso.
 * Restituisce anche lo stato di caricamento, l'eventuale errore e una funzione per ricaricare.
 */
export function useDati(percorso) {
  const [dati, setDati] = useState(null)
  const [errore, setErrore] = useState(null)
  const [caricamento, setCaricamento] = useState(true)
  const [versione, setVersione] = useState(0)

  useEffect(() => {
    if (!percorso) {
      setCaricamento(false)
      return
    }
    let annullato = false
    setCaricamento(true)
    api.get(percorso)
      .then((risultato) => {
        if (!annullato) {
          setDati(risultato)
          setErrore(null)
        }
      })
      .catch((e) => !annullato && setErrore(e.message))
      .finally(() => !annullato && setCaricamento(false))
    return () => {
      annullato = true
    }
  }, [percorso, versione])

  const ricarica = useCallback(() => setVersione((v) => v + 1), [])
  return { dati, errore, caricamento, ricarica }
}

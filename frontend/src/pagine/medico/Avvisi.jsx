import { useState } from 'react'
import { Link, useOutletContext } from 'react-router-dom'
import { api } from '../../api.js'
import { useDati } from '../../hooks.js'
import * as f from '../../formato.js'
import { Caricamento, Errore, Intestazione, Vuoto } from '../../componenti/Ui.jsx'

export default function Avvisi() {
  const [soloNonLetti, setSoloNonLetti] = useState(true)
  const { dati, errore, caricamento, ricarica } = useDati(`/medico/avvisi?soloNonLetti=${soloNonLetti}`)
  const [erroreAzione, setErroreAzione] = useState(null)
  const { aggiornaContatori } = useOutletContext()

  const aggiorna = () => {
    ricarica()
    aggiornaContatori()
  }

  const segnaLetto = async (avviso) => {
    try {
      await api.post(`/medico/avvisi/${avviso.id}/letto`)
      aggiorna()
    } catch (e) {
      setErroreAzione(e.message)
    }
  }

  const segnaTutti = async () => {
    try {
      await Promise.all(dati.filter((a) => !a.letto).map((a) => api.post(`/medico/avvisi/${a.id}/letto`)))
      aggiorna()
    } catch (e) {
      setErroreAzione(e.message)
    }
  }

  return (
    <>
      <Intestazione titolo="Avvisi" sottotitolo="Misurazioni dei tuoi pazienti fuori dalle soglie che hai impostato">
        {soloNonLetti && dati?.length > 0 && <button className="btn secondario" onClick={segnaTutti}>Segna tutti come letti</button>}
      </Intestazione>
      <Errore messaggio={errore || erroreAzione} />
      <div className="card">
        <div className="tabs" role="tablist">
          <button role="tab" className={soloNonLetti ? 'attivo' : ''} onClick={() => setSoloNonLetti(true)}>Da leggere</button>
          <button role="tab" className={!soloNonLetti ? 'attivo' : ''} onClick={() => setSoloNonLetti(false)}>Tutti</button>
        </div>
        {caricamento ? <Caricamento /> : !dati?.length ? (
          <Vuoto icona="✅">{soloNonLetti ? 'Nessun avviso da leggere.' : 'Nessun avviso.'}</Vuoto>
        ) : (
          <div className="lista">
            {dati.map((a) => (
              <div className="voce" key={a.id} style={a.letto ? { opacity: 0.7 } : undefined}>
                <span className={`badge ${a.letto ? 'grigio' : 'rosso'}`}>{a.letto ? 'Letto' : 'Nuovo'}</span>
                <div className="principale">
                  <div className="titolo"><Link to={`/medico/pazienti/${a.pazienteId}`}>{a.paziente}</Link></div>
                  <div>{a.messaggio}</div>
                  <div className="piccolo tenue">Rilevato il {f.dataOra(a.creatoIl)}</div>
                </div>
                <Link className="btn secondario piccolo" to={`/medico/pazienti/${a.pazienteId}`}>Apri scheda</Link>
                {!a.letto && <button className="btn piccolo" onClick={() => segnaLetto(a)}>Segna come letto</button>}
              </div>
            ))}
          </div>
        )}
      </div>
    </>
  )
}

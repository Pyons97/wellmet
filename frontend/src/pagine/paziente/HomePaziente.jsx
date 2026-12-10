import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useDati } from '../../hooks.js'
import { useSessione } from '../../sessione.jsx'
import * as f from '../../formato.js'
import { gruppiPresenti, ultimoValore } from '../../parametri.js'
import { Caricamento, DataBox, Errore, Intestazione, Vuoto } from '../../componenti/Ui.jsx'
import DettaglioReferto from '../../componenti/DettaglioReferto.jsx'

const saluto = () => {
  const h = new Date().getHours()
  return h < 13 ? 'Buongiorno' : h < 18 ? 'Buon pomeriggio' : 'Buonasera'
}

export default function HomePaziente() {
  const { utente } = useSessione()
  const appuntamenti = useDati('/paziente/appuntamenti')
  const referti = useDati('/paziente/referti')
  const misurazioni = useDati('/paziente/misurazioni')
  const [refertoAperto, setRefertoAperto] = useState(null)

  const prossime = (appuntamenti.dati ?? [])
    .filter((a) => a.stato === 'PRENOTATO' && new Date(a.inizio) > new Date())
    .sort((a, b) => a.inizio.localeCompare(b.inizio))
  const prossima = prossime[0]

  return (
    <>
      <Intestazione titolo={`${saluto()}, ${utente.nome}`} sottotitolo="Ecco un riepilogo della tua salute e delle tue visite">
        <Link className="btn" to="/paziente/prenota">Prenota una visita</Link>
      </Intestazione>
      <Errore messaggio={appuntamenti.errore || referti.errore || misurazioni.errore} />

      <div className="griglia griglia-2">
        <div className="card">
          <div className="card-titolo">
            <h2>Prossima visita</h2>
            <Link to="/paziente/appuntamenti">Tutti gli appuntamenti</Link>
          </div>
          {appuntamenti.caricamento ? <Caricamento /> : prossima ? (
            <>
              <div className="voce" style={{ padding: 0 }}>
                <DataBox iso={prossima.inizio} />
                <div className="principale">
                  <div className="titolo">{prossima.specializzazione} · {prossima.medico}</div>
                  <div className="tenue">{f.dataLunga(prossima.inizio)} alle {f.ora(prossima.inizio)}</div>
                  {prossima.motivo && <div className="piccolo tenue">Motivo: {prossima.motivo}</div>}
                </div>
              </div>
              {prossime.length > 1 && (
                <p className="piccolo tenue mt">
                  {prossime.length === 2 ? 'Hai un\'altra visita in programma.' : `Hai altre ${prossime.length - 1} visite in programma.`}
                </p>
              )}
            </>
          ) : (
            <Vuoto icona="🗓️">Nessuna visita in programma.<br /><Link to="/paziente/prenota">Prenotane una</Link></Vuoto>
          )}
        </div>

        <div className="card">
          <div className="card-titolo">
            <h2>Ultimi referti</h2>
            <Link to="/paziente/referti">Archivio referti</Link>
          </div>
          {referti.caricamento ? <Caricamento /> : referti.dati?.length ? (
            <div className="lista">
              {referti.dati.slice(0, 3).map((r) => (
                <div className="voce" key={r.id}>
                  <div className="principale">
                    <div className="titolo">{r.specializzazione}</div>
                    <div className="piccolo tenue">{r.medico} · {f.data(r.dataVisita)}</div>
                  </div>
                  <button className="btn secondario piccolo" onClick={() => setRefertoAperto(r)}>Apri</button>
                </div>
              ))}
            </div>
          ) : <Vuoto icona="📄">Non ci sono ancora referti.</Vuoto>}
        </div>
      </div>

      <div className="card mt">
        <div className="card-titolo">
          <h2>I tuoi ultimi valori</h2>
          <Link to="/paziente/diario">Apri il diario della salute</Link>
        </div>
        {misurazioni.caricamento ? <Caricamento /> : misurazioni.dati?.length ? (
          <div className="griglia griglia-auto">
            {gruppiPresenti(misurazioni.dati).map((g) => {
              const ultimo = ultimoValore(g, misurazioni.dati)
              return (
                <div key={g.chiave} className={`parametro${ultimo.fuoriSoglia ? ' fuori' : ''}`}>
                  <div className="nome-par">{g.etichetta}</div>
                  <div className="valore-par">{ultimo.testo}<small>{g.unita}</small></div>
                  <div className="piccolo tenue">
                    {f.dataOra(ultimo.rilevataIl)}
                    {ultimo.fuoriSoglia && <> · <span className="badge rosso">Fuori soglia</span></>}
                  </div>
                </div>
              )
            })}
          </div>
        ) : (
          <Vuoto icona="💓">Non hai ancora registrato valori.<br /><Link to="/paziente/diario">Inizia dal diario della salute</Link></Vuoto>
        )}
      </div>

      {refertoAperto && <DettaglioReferto referto={refertoAperto} onChiudi={() => setRefertoAperto(null)} />}
    </>
  )
}

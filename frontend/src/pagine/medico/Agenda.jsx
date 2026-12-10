import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useDati } from '../../hooks.js'
import * as f from '../../formato.js'
import { Caricamento, Errore, Intestazione, StatoAppuntamento, Successo, Vuoto } from '../../componenti/Ui.jsx'
import ModuloReferto from '../../componenti/ModuloReferto.jsx'

/** Lunedì della settimana che contiene la data indicata. */
const lunediDi = (d) => {
  const copia = new Date(d)
  copia.setHours(0, 0, 0, 0)
  copia.setDate(copia.getDate() - ((copia.getDay() + 6) % 7))
  return copia
}

export default function Agenda() {
  const [lunedi, setLunedi] = useState(() => lunediDi(new Date()))
  const domenica = f.aggiungiGiorni(lunedi, 6)
  const { dati, errore, caricamento, ricarica } = useDati(`/medico/agenda?dal=${f.isoGiorno(lunedi)}&al=${f.isoGiorno(domenica)}`)
  const [daRefertare, setDaRefertare] = useState(null)
  const [messaggio, setMessaggio] = useState(null)
  const [mostraAnnullati, setMostraAnnullati] = useState(false)

  const visibili = (dati ?? []).filter((a) => mostraAnnullati || a.stato !== 'ANNULLATO')
  const giorni = Array.from({ length: 7 }, (_, i) => f.aggiungiGiorni(lunedi, i))
  const titoloSettimana = `${lunedi.toLocaleDateString('it-IT', { day: 'numeric', month: 'long' })} – ${domenica.toLocaleDateString('it-IT', { day: 'numeric', month: 'long', year: 'numeric' })}`

  return (
    <>
      <Intestazione titolo="Agenda" sottotitolo={`Settimana dal ${titoloSettimana}`}>
        <button className="btn secondario" onClick={() => setLunedi(f.aggiungiGiorni(lunedi, -7))}>← Precedente</button>
        <button className="btn secondario" onClick={() => setLunedi(lunediDi(new Date()))}>Oggi</button>
        <button className="btn secondario" onClick={() => setLunedi(f.aggiungiGiorni(lunedi, 7))}>Successiva →</button>
      </Intestazione>
      <Errore messaggio={errore} />
      <Successo messaggio={messaggio} />

      <label className="riga piccolo tenue" style={{ marginBottom: 14, width: 'fit-content' }}>
        <input type="checkbox" style={{ width: 'auto' }} checked={mostraAnnullati}
          onChange={(e) => setMostraAnnullati(e.target.checked)} />
        Mostra anche le visite annullate
      </label>

      {caricamento ? <Caricamento /> : giorni.map((g) => {
        const delGiorno = visibili.filter((a) => f.stessoGiorno(a.inizio, g))
        const oggi = f.stessoGiorno(g, new Date())
        if (delGiorno.length === 0 && (g.getDay() === 0 || g.getDay() === 6)) return null
        return (
          <div className="card" key={g.toISOString()} style={oggi ? { borderColor: '#9fd0dc' } : undefined}>
            <div className="card-titolo">
              <h2 style={{ textTransform: 'capitalize' }}>{f.dataLunga(g)}</h2>
              {oggi && <span className="badge">Oggi</span>}
            </div>
            {delGiorno.length === 0 ? <p className="tenue piccolo">Nessuna visita.</p> : (
              <div className="lista">
                {delGiorno.map((a) => {
                  const iniziata = new Date(a.inizio) <= new Date()
                  return (
                    <div className="voce" key={a.id}>
                      <div className="orario">{f.ora(a.inizio)}</div>
                      <div className="principale">
                        <div className="titolo"><Link to={`/medico/pazienti/${a.pazienteId}`}>{a.paziente}</Link></div>
                        <div className="piccolo tenue">{a.motivo || 'Nessun motivo indicato'}</div>
                      </div>
                      <StatoAppuntamento appuntamento={a} />
                      {a.stato === 'PRENOTATO' && iniziata && (
                        <button className="btn piccolo" onClick={() => setDaRefertare(a)}>Scrivi referto</button>
                      )}
                    </div>
                  )
                })}
              </div>
            )}
          </div>
        )
      })}
      {!caricamento && visibili.length === 0 && <Vuoto icona="🗓️">Nessuna visita in questa settimana.</Vuoto>}

      {daRefertare && (
        <ModuloReferto appuntamento={daRefertare} onChiudi={() => setDaRefertare(null)}
          onEmesso={() => {
            setMessaggio(`Referto emesso per ${daRefertare.paziente}: è già visibile nella sua area personale.`)
            setDaRefertare(null)
            ricarica()
          }} />
      )}
    </>
  )
}

import { useState } from 'react'
import { api } from '../../api.js'
import { useDati } from '../../hooks.js'
import * as f from '../../formato.js'
import { Caricamento, Errore, Intestazione, Successo, Vuoto } from '../../componenti/Ui.jsx'

const domani = () => f.isoGiorno(f.aggiungiGiorni(new Date(), 1))

/** Il medico apre nuove fasce orarie prenotabili e gestisce quelle esistenti. */
export default function Disponibilita() {
  const oggi = new Date()
  const { dati, errore, caricamento, ricarica } = useDati(
    `/medico/fasce?dal=${f.isoGiorno(oggi)}&al=${f.isoGiorno(f.aggiungiGiorni(oggi, 21))}`)
  const [modulo, setModulo] = useState({ data: domani(), oraInizio: '09:00', oraFine: '13:00', durataMinuti: 30 })
  const [esito, setEsito] = useState(null)
  const [erroreAzione, setErroreAzione] = useState(null)
  const [invio, setInvio] = useState(false)

  const crea = async (e) => {
    e.preventDefault()
    setEsito(null)
    setErroreAzione(null)
    setInvio(true)
    try {
      const create = await api.post('/medico/fasce', { ...modulo, durataMinuti: Number(modulo.durataMinuti) })
      setEsito(`Aperte ${create.length} nuove fasce per ${f.dataLunga(create[0].inizio)}.`)
      ricarica()
    } catch (err) {
      setErroreAzione(err.message)
    } finally {
      setInvio(false)
    }
  }

  const elimina = async (fascia) => {
    setEsito(null)
    setErroreAzione(null)
    try {
      await api.delete(`/medico/fasce/${fascia.id}`)
      ricarica()
    } catch (err) {
      setErroreAzione(err.message)
    }
  }

  // Fasce future raggruppate per giorno
  const future = (dati ?? []).filter((x) => new Date(x.inizio) > new Date())
  const perGiorno = Object.entries(future.reduce((acc, x) => {
    (acc[x.inizio.slice(0, 10)] ??= []).push(x)
    return acc
  }, {}))

  const campo = (nome) => ({ value: modulo[nome], onChange: (e) => setModulo({ ...modulo, [nome]: e.target.value }) })

  return (
    <>
      <Intestazione titolo="Disponibilità" sottotitolo="Apri le fasce orarie in cui i pazienti possono prenotare" />
      <Errore messaggio={errore || erroreAzione} />
      <Successo messaggio={esito} />

      <div className="card">
        <div className="card-titolo"><h2>Apri nuove disponibilità</h2></div>
        <form onSubmit={crea}>
          <div className="form-riga">
            <div className="campo"><label htmlFor="data">Giorno</label>
              <input id="data" type="date" required min={f.isoGiorno(oggi)} {...campo('data')} /></div>
            <div className="campo"><label htmlFor="da">Dalle</label><input id="da" type="time" required {...campo('oraInizio')} /></div>
            <div className="campo"><label htmlFor="a">Alle</label><input id="a" type="time" required {...campo('oraFine')} /></div>
            <div className="campo"><label htmlFor="durata">Durata visita</label>
              <select id="durata" {...campo('durataMinuti')}>
                {[15, 20, 30, 45, 60].map((m) => <option key={m} value={m}>{m} minuti</option>)}
              </select>
            </div>
          </div>
          <button className="btn" disabled={invio}>{invio ? 'Creazione…' : 'Crea fasce orarie'}</button>
          <span className="piccolo tenue" style={{ marginLeft: 12 }}>Gli orari già occupati da altre fasce vengono saltati.</span>
        </form>
      </div>

      <div className="card">
        <div className="card-titolo">
          <h2>Prossime tre settimane</h2>
          <div className="riga piccolo">
            <span className="chip attivo" style={{ padding: '2px 10px', cursor: 'default' }}>Prenotata</span>
            <span className="chip" style={{ padding: '2px 10px', cursor: 'default' }}>Libera</span>
          </div>
        </div>
        {caricamento ? <Caricamento /> : perGiorno.length === 0 ? (
          <Vuoto icona="⏳">Nessuna disponibilità aperta.</Vuoto>
        ) : perGiorno.map(([giorno, fasce]) => (
          <div key={giorno} className="voce" style={{ alignItems: 'flex-start' }}>
            <div style={{ width: 150, flex: 'none' }}>
              <div className="titolo" style={{ textTransform: 'capitalize' }}>{f.dataBreve(`${giorno}T00:00`)}</div>
              <div className="piccolo tenue">
                {fasce.filter((x) => x.prenotata).length} prenotate su {fasce.length}
              </div>
            </div>
            <div className="chips">
              {fasce.map((x) => (
                <span key={x.id} className={`chip${x.prenotata ? ' attivo' : ''}`}
                  style={{ cursor: 'default', padding: '5px 10px', display: 'inline-flex', gap: 6, alignItems: 'center' }}>
                  {f.ora(x.inizio)}
                  {!x.prenotata && (
                    <button onClick={() => elimina(x)} title="Elimina fascia" aria-label={`Elimina fascia delle ${f.ora(x.inizio)}`}
                      style={{ border: 'none', background: 'none', cursor: 'pointer', color: '#9aa9b0', padding: 0, fontSize: '1rem', lineHeight: 1 }}>
                      ×
                    </button>
                  )}
                </span>
              ))}
            </div>
          </div>
        ))}
      </div>
    </>
  )
}

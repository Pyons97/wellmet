import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../../api.js'
import { useDati } from '../../hooks.js'
import * as f from '../../formato.js'
import {
  Caricamento, DataBox, Errore, Finestra, Intestazione, StatoAppuntamento, Successo, Vuoto,
} from '../../componenti/Ui.jsx'
import DettaglioReferto from '../../componenti/DettaglioReferto.jsx'

export default function Appuntamenti() {
  const { dati, errore, caricamento, ricarica } = useDati('/paziente/appuntamenti')
  const [scheda, setScheda] = useState('prossimi')
  const [daAnnullare, setDaAnnullare] = useState(null)
  const [referto, setReferto] = useState(null)
  const [messaggio, setMessaggio] = useState(null)
  const [erroreAzione, setErroreAzione] = useState(null)

  const adesso = new Date()
  const prossimi = (dati ?? []).filter((a) => new Date(a.inizio) > adesso && a.stato !== 'ANNULLATO')
    .sort((a, b) => a.inizio.localeCompare(b.inizio))
  const passati = (dati ?? []).filter((a) => !prossimi.includes(a))
  const elenco = scheda === 'prossimi' ? prossimi : passati

  const annulla = async () => {
    setErroreAzione(null)
    try {
      await api.post(`/paziente/appuntamenti/${daAnnullare.id}/annulla`)
      setMessaggio(`Visita del ${f.data(daAnnullare.inizio)} annullata. L'orario è di nuovo disponibile per altri pazienti.`)
      setDaAnnullare(null)
      ricarica()
    } catch (e) {
      setErroreAzione(e.message)
    }
  }

  const apriReferto = async (id) => {
    try {
      setReferto(await api.get(`/paziente/referti/${id}`))
    } catch (e) {
      setErroreAzione(e.message)
    }
  }

  return (
    <>
      <Intestazione titolo="I miei appuntamenti" sottotitolo="Visite prenotate, svolte e annullate">
        <Link className="btn" to="/paziente/prenota">Nuova prenotazione</Link>
      </Intestazione>
      <Errore messaggio={errore || (!daAnnullare && erroreAzione)} />
      <Successo messaggio={messaggio} />

      <div className="card">
        <div className="tabs" role="tablist">
          <button role="tab" className={scheda === 'prossimi' ? 'attivo' : ''} onClick={() => setScheda('prossimi')}>
            In programma ({prossimi.length})
          </button>
          <button role="tab" className={scheda === 'passati' ? 'attivo' : ''} onClick={() => setScheda('passati')}>
            Storico ({passati.length})
          </button>
        </div>

        {caricamento ? <Caricamento /> : elenco.length === 0 ? (
          <Vuoto icona="🗓️">{scheda === 'prossimi' ? 'Nessuna visita in programma.' : 'Nessuna visita nello storico.'}</Vuoto>
        ) : (
          <div className="lista">
            {elenco.map((a) => (
              <div className="voce" key={a.id}>
                <DataBox iso={a.inizio} />
                <div className="principale">
                  <div className="titolo">{a.specializzazione} · {a.medico}</div>
                  <div className="tenue piccolo">{f.dataLunga(a.inizio)}, ore {f.ora(a.inizio)}</div>
                  {a.motivo && <div className="tenue piccolo">Motivo: {a.motivo}</div>}
                </div>
                <StatoAppuntamento appuntamento={a} />
                {a.refertoId && (
                  <button className="btn secondario piccolo" onClick={() => apriReferto(a.refertoId)}>Vedi referto</button>
                )}
                {a.annullabile && (
                  <button className="btn pericolo piccolo" onClick={() => { setErroreAzione(null); setDaAnnullare(a) }}>Annulla</button>
                )}
                {!a.annullabile && a.stato === 'PRENOTATO' && new Date(a.inizio) > adesso && (
                  <span className="piccolo tenue" title="Gli annullamenti online sono possibili fino a 24 ore prima">
                    Non più annullabile online
                  </span>
                )}
              </div>
            ))}
          </div>
        )}
      </div>

      {daAnnullare && (
        <Finestra titolo="Annullare la visita?" onChiudi={() => setDaAnnullare(null)}
          piede={(
            <>
              <button className="btn secondario" onClick={() => setDaAnnullare(null)}>Mantieni</button>
              <button className="btn pericolo" onClick={annulla}>Sì, annulla la visita</button>
            </>
          )}>
          <Errore messaggio={erroreAzione} />
          <p>
            Stai annullando la visita di <strong>{daAnnullare.specializzazione}</strong> con {daAnnullare.medico} del{' '}
            {f.dataLunga(daAnnullare.inizio)} alle {f.ora(daAnnullare.inizio)}.
          </p>
          <p className="tenue mt">L'orario tornerà disponibile per altri pazienti.</p>
        </Finestra>
      )}

      {referto && <DettaglioReferto referto={referto} onChiudi={() => setReferto(null)} />}
    </>
  )
}

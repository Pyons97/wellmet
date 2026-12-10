import { useState } from 'react'
import { useDati } from '../../hooks.js'
import * as f from '../../formato.js'
import { Caricamento, Errore, Intestazione, Vuoto } from '../../componenti/Ui.jsx'
import DettaglioReferto from '../../componenti/DettaglioReferto.jsx'

export default function Referti() {
  const { dati, errore, caricamento } = useDati('/paziente/referti')
  const [aperto, setAperto] = useState(null)

  return (
    <>
      <Intestazione titolo="I miei referti" sottotitolo="Gli esiti delle tue visite, disponibili appena il medico li emette" />
      <Errore messaggio={errore} />
      <div className="card">
        {caricamento ? <Caricamento /> : !dati?.length ? (
          <Vuoto icona="📄">Non ci sono ancora referti.</Vuoto>
        ) : (
          <table>
            <thead>
              <tr><th>Data visita</th><th>Specialità</th><th>Medico</th><th>Diagnosi</th><th /></tr>
            </thead>
            <tbody>
              {dati.map((r) => (
                <tr key={r.id} className="cliccabile" onClick={() => setAperto(r)}>
                  <td>{f.data(r.dataVisita)}</td>
                  <td><strong>{r.specializzazione}</strong></td>
                  <td>{r.medico}</td>
                  <td className="tenue piccolo" style={{ maxWidth: 360 }}>
                    {r.diagnosi.length > 90 ? `${r.diagnosi.slice(0, 90)}…` : r.diagnosi}
                  </td>
                  <td><button className="btn secondario piccolo">Apri</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
      {aperto && <DettaglioReferto referto={aperto} onChiudi={() => setAperto(null)} />}
    </>
  )
}

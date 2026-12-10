import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useDati } from '../../hooks.js'
import * as f from '../../formato.js'
import { Caricamento, Errore, Intestazione, Vuoto } from '../../componenti/Ui.jsx'

export default function Pazienti() {
  const { dati, errore, caricamento } = useDati('/medico/pazienti')
  const [cerca, setCerca] = useState('')
  const vai = useNavigate()

  const testo = cerca.trim().toLowerCase()
  const filtrati = (dati ?? []).filter((p) =>
    !testo || `${p.nome} ${p.cognome} ${p.codiceFiscale}`.toLowerCase().includes(testo))

  return (
    <>
      <Intestazione titolo="I miei pazienti" sottotitolo="Pazienti con almeno una visita con te: in cima chi ha avvisi da leggere">
        <input type="search" placeholder="Cerca per nome o codice fiscale" value={cerca}
          onChange={(e) => setCerca(e.target.value)} style={{ width: 280 }} aria-label="Cerca paziente" />
      </Intestazione>
      <Errore messaggio={errore} />
      <div className="card">
        {caricamento ? <Caricamento /> : filtrati.length === 0 ? (
          <Vuoto icona="🧑‍⚕️">{testo ? 'Nessun paziente corrisponde alla ricerca.' : 'Non hai ancora pazienti.'}</Vuoto>
        ) : (
          <table>
            <thead>
              <tr><th>Paziente</th><th>Età</th><th>Codice fiscale</th><th>Ultima visita</th><th>Prossima visita</th><th>Avvisi</th></tr>
            </thead>
            <tbody>
              {filtrati.map((p) => (
                <tr key={p.id} className="cliccabile" onClick={() => vai(`/medico/pazienti/${p.id}`)}>
                  <td><strong>{p.cognome} {p.nome}</strong></td>
                  <td>{p.eta} anni</td>
                  <td className="tenue piccolo">{p.codiceFiscale}</td>
                  <td>{f.data(p.ultimaVisita)}</td>
                  <td>{f.data(p.prossimaVisita)}</td>
                  <td>
                    {p.avvisiNonLetti > 0
                      ? <span className="badge rosso">{p.avvisiNonLetti} da leggere</span>
                      : <span className="badge grigio">Nessuno</span>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </>
  )
}

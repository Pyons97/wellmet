import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api } from '../../api.js'
import { useDati } from '../../hooks.js'
import * as f from '../../formato.js'
import { gruppiPresenti, gruppoDi, serieDelGruppo, ultimoValore } from '../../parametri.js'
import { Caricamento, Errore, Intestazione, Successo, Vuoto } from '../../componenti/Ui.jsx'
import GraficoParametro from '../../componenti/GraficoParametro.jsx'
import DettaglioReferto from '../../componenti/DettaglioReferto.jsx'

/** Scheda del paziente vista dal medico: andamento dei parametri, soglie di allerta e storico referti. */
export default function SchedaPaziente() {
  const { id } = useParams()
  const paziente = useDati(`/medico/pazienti/${id}`)
  const [scheda, setScheda] = useState('andamento')
  const p = paziente.dati

  if (paziente.errore) {
    return (
      <>
        <Intestazione titolo="Scheda paziente" />
        <Errore messaggio={paziente.errore} />
        <Link to="/medico/pazienti">← Torna ai pazienti</Link>
      </>
    )
  }
  if (!p) return <Caricamento />

  return (
    <>
      <p className="piccolo" style={{ marginBottom: 8 }}><Link to="/medico/pazienti">← I miei pazienti</Link></p>
      <Intestazione titolo={`${p.nome} ${p.cognome}`}
        sottotitolo={`${p.eta} anni · nato/a il ${f.data(p.dataNascita)} · ${p.codiceFiscale}`}>
        {p.avvisiNonLetti > 0 && <span className="badge rosso">{p.avvisiNonLetti} avvisi da leggere</span>}
      </Intestazione>

      <div className="griglia griglia-stat" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))' }}>
        <div className="stat"><div className="etichetta">Ultima visita con te</div><div className="titolo">{f.data(p.ultimaVisita)}</div></div>
        <div className="stat"><div className="etichetta">Prossima visita</div><div className="titolo">{f.data(p.prossimaVisita)}</div></div>
        <div className="stat"><div className="etichetta">Contatti</div><div className="piccolo">{p.email}<br />{p.telefono || 'Telefono non indicato'}</div></div>
      </div>

      <div className="card">
        <div className="tabs" role="tablist">
          {[['andamento', 'Andamento parametri'], ['soglie', 'Soglie di allerta'], ['referti', 'Referti']].map(([chiave, testo]) => (
            <button key={chiave} role="tab" className={scheda === chiave ? 'attivo' : ''} onClick={() => setScheda(chiave)}>{testo}</button>
          ))}
        </div>
        {scheda === 'andamento' && <Andamento pazienteId={id} />}
        {scheda === 'soglie' && <Soglie pazienteId={id} />}
        {scheda === 'referti' && <RefertiPaziente pazienteId={id} />}
      </div>
    </>
  )
}

function Andamento({ pazienteId }) {
  const misurazioni = useDati(`/medico/pazienti/${pazienteId}/misurazioni`)
  const soglie = useDati(`/medico/pazienti/${pazienteId}/soglie`)
  const [selezionato, setSelezionato] = useState(null)

  if (misurazioni.caricamento) return <Caricamento />
  const elenco = misurazioni.dati ?? []
  const presenti = gruppiPresenti(elenco)
  if (presenti.length === 0) return <Vuoto icona="📈">Il paziente non ha ancora registrato misurazioni.</Vuoto>

  const gruppo = gruppoDi(selezionato ?? presenti[0].chiave)
  const soglieGruppo = (soglie.dati ?? []).filter((s) => gruppo.tipi.includes(s.tipo))
  const registrazioni = elenco.filter((m) => gruppo.tipi.includes(m.tipo)).reverse().slice(0, 10)

  return (
    <>
      <Errore messaggio={misurazioni.errore} />
      <div className="griglia griglia-auto" style={{ marginBottom: 20 }}>
        {presenti.map((g) => {
          const ultimo = ultimoValore(g, elenco)
          return (
            <button key={g.chiave} className={`parametro scelta${ultimo.fuoriSoglia ? ' fuori' : ''}${g.chiave === gruppo.chiave ? ' selezionata' : ''}`}
              aria-pressed={g.chiave === gruppo.chiave} onClick={() => setSelezionato(g.chiave)}>
              <span className="nome-par">{g.etichetta}</span>
              <span className="valore-par">{ultimo.testo}<small>{g.unita}</small></span>
              <span className="piccolo tenue blocco">{f.dataOra(ultimo.rilevataIl)}</span>
            </button>
          )
        })}
      </div>
      <GraficoParametro serie={serieDelGruppo(gruppo, elenco)} soglie={soglieGruppo} />
      <h3 className="mt" style={{ marginBottom: 8 }}>Ultime registrazioni · {gruppo.etichetta}</h3>
      <table>
        <thead><tr><th>Data</th><th>Parametro</th><th>Valore</th><th>Note del paziente</th><th /></tr></thead>
        <tbody>
          {registrazioni.map((m) => (
            <tr key={m.id}>
              <td>{f.dataOra(m.rilevataIl)}</td>
              <td>{m.etichetta}</td>
              <td className="numero">{f.numero(m.valore)} <span className="tenue piccolo">{m.unita}</span></td>
              <td className="tenue piccolo">{m.note}</td>
              <td>{m.fuoriSoglia && <span className="badge rosso">Fuori soglia</span>}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  )
}

function Soglie({ pazienteId }) {
  const parametri = useDati('/parametri')
  const soglie = useDati(`/medico/pazienti/${pazienteId}/soglie`)
  const [valori, setValori] = useState({})
  const [errore, setErrore] = useState(null)
  const [esito, setEsito] = useState(null)
  const [invio, setInvio] = useState(false)

  // Allinea il modulo alle soglie salvate sul server
  useEffect(() => {
    if (!soglie.dati) return
    const iniziali = {}
    soglie.dati.forEach((s) => { iniziali[s.tipo] = { minimo: s.minimo ?? '', massimo: s.massimo ?? '' } })
    setValori(iniziali)
  }, [soglie.dati])

  if (parametri.caricamento || soglie.caricamento) return <Caricamento />

  const imposta = (tipo, campo, valore) => setValori({ ...valori, [tipo]: { ...valori[tipo], [campo]: valore } })
  const comeNumero = (v) => (v === '' || v == null ? null : Number(String(v).replace(',', '.')))

  const salva = async () => {
    setErrore(null)
    setEsito(null)
    setInvio(true)
    const esistenti = new Set((soglie.dati ?? []).map((s) => s.tipo))
    const daInviare = parametri.dati
      .map((p) => ({ tipo: p.codice, minimo: comeNumero(valori[p.codice]?.minimo), massimo: comeNumero(valori[p.codice]?.massimo) }))
      .filter((s) => esistenti.has(s.tipo) || s.minimo != null || s.massimo != null)
    // Un testo non numerico diventerebbe un campo vuoto: meglio segnalarlo che salvare una soglia diversa
    const nonNumerico = (v) => v != null && !Number.isFinite(v)
    const errata = daInviare.find((s) => nonNumerico(s.minimo) || nonNumerico(s.massimo))
    if (errata) {
      const etichetta = parametri.dati.find((p) => p.codice === errata.tipo).etichetta
      setErrore(`Per ${etichetta.toLowerCase()} inserisci numeri validi, ad esempio 90 oppure 37,5`)
      setInvio(false)
      return
    }
    try {
      await api.put(`/medico/pazienti/${pazienteId}/soglie`, daInviare)
      setEsito('Soglie salvate. Le prossime misurazioni del paziente saranno confrontate con questi valori.')
      soglie.ricarica()
    } catch (e) {
      setErrore(e.message)
    } finally {
      setInvio(false)
    }
  }

  return (
    <>
      <p className="tenue" style={{ marginBottom: 16 }}>
        Quando il paziente registra un valore fuori da questi intervalli ricevi un avviso. Lascia vuoti i campi dei parametri da non monitorare.
      </p>
      <Errore messaggio={errore || soglie.errore} />
      <Successo messaggio={esito} />
      <table>
        <thead><tr><th>Parametro</th><th>Minimo</th><th>Massimo</th><th>Unità</th></tr></thead>
        <tbody>
          {parametri.dati?.map((p) => (
            <tr key={p.codice}>
              <td><strong>{p.etichetta}</strong></td>
              <td><input inputMode="decimal" style={{ maxWidth: 120 }} aria-label={`Minimo ${p.etichetta}`}
                value={valori[p.codice]?.minimo ?? ''} onChange={(e) => imposta(p.codice, 'minimo', e.target.value)} /></td>
              <td><input inputMode="decimal" style={{ maxWidth: 120 }} aria-label={`Massimo ${p.etichetta}`}
                value={valori[p.codice]?.massimo ?? ''} onChange={(e) => imposta(p.codice, 'massimo', e.target.value)} /></td>
              <td className="tenue">{p.unita}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <button className="btn mt" onClick={salva} disabled={invio}>{invio ? 'Salvataggio…' : 'Salva soglie'}</button>
    </>
  )
}

function RefertiPaziente({ pazienteId }) {
  const { dati, errore, caricamento } = useDati(`/medico/pazienti/${pazienteId}/referti`)
  const [aperto, setAperto] = useState(null)

  if (caricamento) return <Caricamento />
  return (
    <>
      <Errore messaggio={errore} />
      {!dati?.length ? <Vuoto icona="📄">Nessun referto per questo paziente.</Vuoto> : (
        <div className="lista">
          {dati.map((r) => (
            <div className="voce" key={r.id}>
              <div className="principale">
                <div className="titolo">{r.specializzazione} · {f.data(r.dataVisita)}</div>
                <div className="piccolo tenue">{r.medico}</div>
                <div className="piccolo">{r.diagnosi}</div>
              </div>
              <button className="btn secondario piccolo" onClick={() => setAperto(r)}>Apri</button>
            </div>
          ))}
        </div>
      )}
      {aperto && <DettaglioReferto referto={aperto} onChiudi={() => setAperto(null)} />}
    </>
  )
}

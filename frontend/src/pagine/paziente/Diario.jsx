import { useState } from 'react'
import { api } from '../../api.js'
import { useDati } from '../../hooks.js'
import * as f from '../../formato.js'
import { GRUPPI, gruppiPresenti, gruppoDi, serieDelGruppo } from '../../parametri.js'
import { Caricamento, Errore, Intestazione, Successo, Vuoto } from '../../componenti/Ui.jsx'
import GraficoParametro from '../../componenti/GraficoParametro.jsx'

const nuovoModulo = () => ({ gruppo: 'PRESSIONE', valore: '', valore2: '', quando: f.isoDataOra(new Date()), note: '' })

/** Diario della salute: registrazione dei parametri e andamento nel tempo. */
/** Descrive i limiti di una soglia: "tra 90 e 140", "almeno 70" oppure "non oltre 140". */
function intervallo({ minimo, massimo }) {
  if (minimo != null && massimo != null) return `tra ${f.numero(minimo)} e ${f.numero(massimo)}`
  return minimo != null ? `almeno ${f.numero(minimo)}` : `non oltre ${f.numero(massimo)}`
}

/** Stesso controllo del backend: un numero compreso nell'intervallo plausibile del parametro. */
function controllaValore(tipo, valore, parametri) {
  const p = parametri?.find((x) => x.codice === tipo)
  const nome = p ? p.etichetta.toLowerCase() : 'il valore'
  if (!Number.isFinite(valore)) return `Inserisci un numero valido per ${nome}`
  if (p && (valore < p.minimoPlausibile || valore > p.massimoPlausibile)) {
    return `Il valore inserito per ${nome} non è plausibile: deve essere compreso tra `
      + `${f.numero(p.minimoPlausibile)} e ${f.numero(p.massimoPlausibile)} ${p.unita}`
  }
  return null
}

export default function Diario() {
  const misurazioni = useDati('/paziente/misurazioni')
  const soglie = useDati('/paziente/soglie')
  const parametri = useDati('/parametri')
  const [selezionato, setSelezionato] = useState(null)
  const [modulo, setModulo] = useState(nuovoModulo)
  const [errore, setErrore] = useState(null)
  const [esito, setEsito] = useState(null)
  const [invio, setInvio] = useState(false)

  const elenco = misurazioni.dati ?? []
  const presenti = gruppiPresenti(elenco)
  const gruppo = gruppoDi(selezionato ?? presenti[0]?.chiave ?? 'PRESSIONE')
  const serie = serieDelGruppo(gruppo, elenco)
  const soglieGruppo = (soglie.dati ?? []).filter((s) => gruppo.tipi.includes(s.tipo))
  const ultime = [...elenco].reverse().slice(0, 12)
  const pressione = modulo.gruppo === 'PRESSIONE'

  const salva = async (e) => {
    e.preventDefault()
    setErrore(null)
    setEsito(null)
    const g = gruppoDi(modulo.gruppo)
    const valori = (pressione ? [modulo.valore, modulo.valore2] : [modulo.valore])
      .map((v) => Number(String(v).replace(',', '.')))
    // Tutti i valori sono controllati prima dell'invio: della pressione non deve restare salvata solo la massima
    const nonValido = valori.map((v, i) => controllaValore(g.tipi[i], v, parametri.dati)).find(Boolean)
    if (nonValido) {
      setErrore(nonValido)
      return
    }
    setInvio(true)
    try {
      const salvate = []
      for (let i = 0; i < valori.length; i++) {
        salvate.push(await api.post('/paziente/misurazioni', {
          tipo: g.tipi[i],
          valore: valori[i],
          rilevataIl: modulo.quando,
          note: modulo.note,
        }))
      }
      const fuori = salvate.some((m) => m.fuoriSoglia)
      setEsito(fuori
        ? 'Valore registrato. È fuori dall\'intervallo indicato dal tuo medico, che riceverà un avviso.'
        : 'Valore registrato correttamente.')
      setModulo({ ...nuovoModulo(), gruppo: modulo.gruppo })
      setSelezionato(modulo.gruppo)
      misurazioni.ricarica()
    } catch (err) {
      setErrore(err.message)
    } finally {
      setInvio(false)
    }
  }

  return (
    <>
      <Intestazione titolo="Diario della salute"
        sottotitolo="Registra i tuoi valori: i medici che ti seguono vedono l'andamento e vengono avvisati se qualcosa non va" />
      <Errore messaggio={misurazioni.errore} />

      <div className="griglia griglia-diario">
        <div className="card">
          <div className="card-titolo"><h2>Andamento</h2></div>
          {misurazioni.caricamento ? <Caricamento /> : presenti.length === 0 ? (
            <Vuoto icona="📈">Registra il tuo primo valore per vedere il grafico.</Vuoto>
          ) : (
            <>
              <div className="chips" style={{ marginBottom: 16 }}>
                {presenti.map((g) => (
                  <button key={g.chiave} className={`chip${g.chiave === gruppo.chiave ? ' attivo' : ''}`}
                    onClick={() => setSelezionato(g.chiave)}>{g.etichetta}</button>
                ))}
              </div>
              {serie.length > 0
                ? <GraficoParametro serie={serie} soglie={soglieGruppo} />
                : <Vuoto>Nessun valore registrato per questo parametro.</Vuoto>}
              {soglieGruppo.length > 0 && (
                <p className="piccolo tenue mt">
                  Obiettivi indicati dai tuoi medici:{' '}
                  {soglieGruppo.map((s) => `${s.etichetta.toLowerCase()} ${intervallo(s)} ${s.unita} (${s.medico})`).join('; ')}.
                </p>
              )}
            </>
          )}
        </div>

        <div className="card">
          <div className="card-titolo"><h2>Nuovo valore</h2></div>
          <Errore messaggio={errore} />
          <Successo messaggio={esito} />
          <form onSubmit={salva}>
            <div className="campo">
              <label htmlFor="parametro">Parametro</label>
              <select id="parametro" value={modulo.gruppo} onChange={(e) => setModulo({ ...modulo, gruppo: e.target.value })}>
                {GRUPPI.map((g) => <option key={g.chiave} value={g.chiave}>{g.etichetta} ({g.unita})</option>)}
              </select>
            </div>
            {pressione ? (
              <div className="form-riga">
                <div className="campo">
                  <label htmlFor="sist">Massima</label>
                  <input id="sist" inputMode="decimal" required placeholder="es. 125" value={modulo.valore}
                    onChange={(e) => setModulo({ ...modulo, valore: e.target.value })} />
                </div>
                <div className="campo">
                  <label htmlFor="diast">Minima</label>
                  <input id="diast" inputMode="decimal" required placeholder="es. 80" value={modulo.valore2}
                    onChange={(e) => setModulo({ ...modulo, valore2: e.target.value })} />
                </div>
              </div>
            ) : (
              <div className="campo">
                <label htmlFor="valore">Valore ({gruppoDi(modulo.gruppo).unita})</label>
                <input id="valore" inputMode="decimal" required value={modulo.valore}
                  onChange={(e) => setModulo({ ...modulo, valore: e.target.value })} />
              </div>
            )}
            <div className="campo">
              <label htmlFor="quando">Data e ora della rilevazione</label>
              <input id="quando" type="datetime-local" required max={f.isoDataOra(new Date())} value={modulo.quando}
                onChange={(e) => setModulo({ ...modulo, quando: e.target.value })} />
            </div>
            <div className="campo">
              <label htmlFor="note">Note (facoltative)</label>
              <input id="note" maxLength={300} placeholder="es. dopo attività fisica" value={modulo.note}
                onChange={(e) => setModulo({ ...modulo, note: e.target.value })} />
            </div>
            <button className="btn pieno" disabled={invio}>{invio ? 'Salvataggio…' : 'Registra valore'}</button>
          </form>
        </div>
      </div>

      <div className="card mt">
        <div className="card-titolo"><h2>Ultime registrazioni</h2></div>
        {ultime.length === 0 ? <Vuoto>Nessuna registrazione.</Vuoto> : (
          <table>
            <thead><tr><th>Data</th><th>Parametro</th><th>Valore</th><th>Note</th><th /></tr></thead>
            <tbody>
              {ultime.map((m) => (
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
        )}
      </div>
    </>
  )
}

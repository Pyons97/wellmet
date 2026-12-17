import { useEffect, useMemo, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../../api.js'
import { useDati } from '../../hooks.js'
import * as f from '../../formato.js'
import { Caricamento, Errore, Intestazione, Vuoto } from '../../componenti/Ui.jsx'

const PASSI = ['Specialità', 'Medico', 'Data e ora', 'Conferma']

// Stessa regola del backend: online si annulla solo fino a 24 ore prima della visita
const entro24Ore = (inizio) => new Date(inizio).getTime() - Date.now() < 24 * 60 * 60 * 1000

// Ricerca che ignora maiuscole e accenti: "pelle" trova Dermatologia e Chirurgia plastica
const normalizza = (testo = '') => testo.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase()

/** Prenotazione guidata in tre passi: specialità → medico → giorno e orario. */
export default function Prenota() {
  const [cerca, setCerca] = useState('')
  const [specialita, setSpecialita] = useState(null)
  const [medico, setMedico] = useState(null)
  const [giorno, setGiorno] = useState(null)
  const [fascia, setFascia] = useState(null)
  const [motivo, setMotivo] = useState('')
  const [errore, setErrore] = useState(null)
  const [invio, setInvio] = useState(false)
  const [prenotato, setPrenotato] = useState(null)

  // Dopo ogni scelta la pagina scorre fino al passo successivo
  const refMedici = useRef(null)
  const refOrari = useRef(null)
  const refConferma = useRef(null)
  const scorriA = (ref) => setTimeout(() => ref.current?.scrollIntoView({ behavior: 'smooth', block: 'start' }), 50)
  useEffect(() => { if (specialita) scorriA(refMedici) }, [specialita])
  useEffect(() => { if (medico) scorriA(refOrari) }, [medico])
  useEffect(() => { if (fascia) scorriA(refConferma) }, [fascia])

  const elencoSpecialita = useDati('/specializzazioni')
  const elencoMedici = useDati(specialita ? `/medici?specializzazioneId=${specialita.id}` : null)
  const fasce = useDati(medico ? `/medici/${medico.id}/fasce-libere` : null)

  const specialitaTrovate = useMemo(() => {
    const chiave = normalizza(cerca.trim())
    return (elencoSpecialita.dati ?? []).filter((s) => normalizza(`${s.nome} ${s.descrizione ?? ''}`).includes(chiave))
  }, [elencoSpecialita.dati, cerca])

  // Fasce libere raggruppate per giorno
  const perGiorno = useMemo(() => {
    const mappa = new Map()
    for (const fascia of fasce.dati ?? []) {
      const chiave = fascia.inizio.slice(0, 10)
      if (!mappa.has(chiave)) mappa.set(chiave, [])
      mappa.get(chiave).push(fascia)
    }
    return mappa
  }, [fasce.dati])

  const passo = prenotato ? 3 : medico ? 2 : specialita ? 1 : 0
  const giornoAttivo = giorno && perGiorno.has(giorno) ? giorno : perGiorno.keys().next().value

  const scegliSpecialita = (s) => { setSpecialita(s); setMedico(null); setFascia(null); setGiorno(null) }
  const scegliMedico = (m) => { setMedico(m); setFascia(null); setGiorno(null) }

  const conferma = async () => {
    setErrore(null)
    setInvio(true)
    try {
      setPrenotato(await api.post('/paziente/appuntamenti', { fasciaId: fascia.id, motivo }))
    } catch (e) {
      setErrore(e.message)
      if (e.stato === 409) { setFascia(null); fasce.ricarica() }
    } finally {
      setInvio(false)
    }
  }

  const ricomincia = () => {
    setPrenotato(null); setCerca(''); setSpecialita(null); setMedico(null); setFascia(null); setGiorno(null); setMotivo('')
  }

  return (
    <>
      <Intestazione titolo="Prenota una visita" sottotitolo="Scegli lo specialista e l'orario che preferisci" />

      <div className="passi" aria-label="Avanzamento della prenotazione">
        {PASSI.map((nome, i) => (
          <div key={nome} className={`passo${i === passo ? ' attivo' : ''}${i < passo ? ' fatto' : ''}`}>
            <span className="numero">{i < passo ? '✓' : i + 1}</span>{nome}
          </div>
        ))}
      </div>

      {prenotato ? (
        <div className="card" style={{ maxWidth: 620 }}>
          <div className="avviso successo">Prenotazione confermata!</div>
          <h2>{prenotato.specializzazione} con {prenotato.medico}</h2>
          <p className="mt">{f.dataLunga(prenotato.inizio)} alle <strong>{f.ora(prenotato.inizio)}</strong></p>
          <p className="tenue piccolo mt">
            Centro Medico Polispecialistico. Ti consigliamo di arrivare 10 minuti prima.{' '}
            {prenotato.annullabile
              ? 'Puoi annullare online fino a 24 ore prima della visita.'
              : 'Mancano meno di 24 ore alla visita: per disdire contatta la segreteria del centro.'}
          </p>
          <div className="riga mt">
            <Link className="btn" to="/paziente/appuntamenti">Vai ai miei appuntamenti</Link>
            <button className="btn secondario" onClick={ricomincia}>Prenota un'altra visita</button>
          </div>
        </div>
      ) : (
        <>
          <div className="card">
            <div className="card-titolo"><h2>1. Scegli la specialità</h2></div>
            <div className="campo" style={{ maxWidth: 380 }}>
              <label htmlFor="cerca-specialita">Cerca una specialità</label>
              <input id="cerca-specialita" type="search" placeholder="es. cuore, pelle, bambini" value={cerca}
                onChange={(e) => setCerca(e.target.value)} />
            </div>
            {elencoSpecialita.caricamento ? <Caricamento /> : specialitaTrovate.length === 0 ? (
              <Vuoto icona="🔍">Nessuna specialità corrisponde alla ricerca.</Vuoto>
            ) : (
              <div className="griglia griglia-auto">
                {specialitaTrovate.map((s) => (
                  <button key={s.id} className={`scelta${specialita?.id === s.id ? ' selezionata' : ''}`}
                    aria-pressed={specialita?.id === s.id} onClick={() => scegliSpecialita(s)}>
                    <span className="scelta-titolo">{s.nome}</span>
                    <span className="scelta-testo">{s.descrizione}</span>
                  </button>
                ))}
              </div>
            )}
          </div>

          {specialita && (
            <div className="card" ref={refMedici}>
              <div className="card-titolo"><h2>2. Scegli il medico</h2></div>
              {elencoMedici.caricamento ? <Caricamento /> : (
                <div className="griglia griglia-auto">
                  {elencoMedici.dati?.map((m) => (
                    <button key={m.id} className={`scelta${medico?.id === m.id ? ' selezionata' : ''}`}
                      aria-pressed={medico?.id === m.id} onClick={() => scegliMedico(m)}>
                      <span className="scelta-titolo">{m.nomeCompleto}</span>
                      <span className="scelta-testo">{m.presentazione}</span>
                    </button>
                  ))}
                </div>
              )}
            </div>
          )}

          {medico && (
            <div className="card" ref={refOrari}>
              <div className="card-titolo"><h2>3. Scegli giorno e orario</h2></div>
              <Errore messaggio={errore || fasce.errore} />
              {fasce.caricamento ? <Caricamento /> : perGiorno.size === 0 ? (
                <Vuoto icona="⏳">Nessuna disponibilità nelle prossime due settimane per questo medico.</Vuoto>
              ) : (
                <>
                  <div className="giorni" role="tablist">
                    {[...perGiorno.entries()].map(([chiave, elenco]) => {
                      const d = new Date(`${chiave}T00:00`)
                      return (
                        <button key={chiave} role="tab" aria-selected={chiave === giornoAttivo}
                          className={`giorno-btn${chiave === giornoAttivo ? ' attivo' : ''}`}
                          onClick={() => { setGiorno(chiave); setFascia(null) }}>
                          <span className="gs">{d.toLocaleDateString('it-IT', { weekday: 'short' })}</span>
                          <span className="gn">{d.getDate()}</span>
                          <span className="gs">{d.toLocaleDateString('it-IT', { month: 'short' })}</span>
                          <span className="gc">{elenco.length} liberi</span>
                        </button>
                      )
                    })}
                  </div>
                  <div className="orari mt">
                    {perGiorno.get(giornoAttivo)?.map((x) => (
                      <button key={x.id} className={`chip${fascia?.id === x.id ? ' attivo' : ''}`} onClick={() => setFascia(x)}>
                        {f.ora(x.inizio)}
                      </button>
                    ))}
                  </div>

                  {fascia && (
                    <div className="mt" style={{ maxWidth: 560 }} ref={refConferma}>
                      <div className="avviso info">
                        <strong>{specialita.nome}</strong> con <strong>{medico.nomeCompleto}</strong>,{' '}
                        {f.dataLunga(fascia.inizio)} dalle {f.ora(fascia.inizio)} alle {f.ora(fascia.fine)}
                      </div>
                      {entro24Ore(fascia.inizio) && (
                        <div className="avviso attenzione">
                          Mancano meno di 24 ore a questa visita: dopo la conferma non potrai annullarla online.
                        </div>
                      )}
                      <div className="campo">
                        <label htmlFor="motivo">Motivo della visita (facoltativo)</label>
                        <textarea id="motivo" maxLength={300} value={motivo} onChange={(e) => setMotivo(e.target.value)}
                          placeholder="Es. controllo periodico, sintomi da segnalare al medico…" />
                      </div>
                      <button className="btn grande" onClick={conferma} disabled={invio}>
                        {invio ? 'Prenotazione in corso…' : 'Conferma prenotazione'}
                      </button>
                    </div>
                  )}
                </>
              )}
            </div>
          )}
        </>
      )}
    </>
  )
}

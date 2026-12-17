// Piccoli componenti riutilizzati in tutte le pagine.
import { useEffect } from 'react'
import * as f from '../formato.js'

export function Logo({ scuro = false }) {
  return (
    <div className={`logo${scuro ? ' scuro' : ''}`}>
      <svg className="marchio" viewBox="0 0 36 36" aria-hidden="true">
        <rect width="36" height="36" rx="10" fill={scuro ? '#0e7490' : 'rgba(255,255,255,0.12)'} />
        <path d="M6 19h5.5l2.8-5.6 4.4 11.2 3.4-7.8 1.7 2.2H30" fill="none" stroke={scuro ? '#fff' : '#7fd8c0'}
          strokeWidth="2.6" strokeLinecap="round" strokeLinejoin="round" />
      </svg>
      <div>
        <div className="nome-logo">Well<span>Met</span></div>
        <div className="sotto">Centro Medico Polispecialistico</div>
      </div>
    </div>
  )
}

export function Intestazione({ titolo, sottotitolo, children }) {
  return (
    <div className="intestazione">
      <div>
        <h1>{titolo}</h1>
        {sottotitolo && <p className="sottotitolo">{sottotitolo}</p>}
      </div>
      {children && <div className="riga">{children}</div>}
    </div>
  )
}

export function Caricamento() {
  return <div className="caricamento">Caricamento…</div>
}

export function Errore({ messaggio }) {
  return messaggio ? <div className="avviso errore" role="alert">{messaggio}</div> : null
}

export function Successo({ messaggio }) {
  return messaggio ? <div className="avviso successo" role="status">{messaggio}</div> : null
}

export function Vuoto({ icona = '📭', children }) {
  return (
    <div className="vuoto">
      <div className="icona" aria-hidden="true">{icona}</div>
      {children}
    </div>
  )
}

const STATI = {
  PRENOTATO: { testo: 'Prenotato', classe: '' },
  COMPLETATO: { testo: 'Completato', classe: 'verde' },
  ANNULLATO: { testo: 'Annullato', classe: 'grigio' },
}

/** Badge dello stato di un appuntamento; una visita passata e non refertata è "da refertare". */
export function StatoAppuntamento({ appuntamento }) {
  const daRefertare = appuntamento.stato === 'PRENOTATO' && new Date(appuntamento.inizio) <= new Date()
  if (daRefertare) return <span className="badge arancio">Da refertare</span>
  const stato = STATI[appuntamento.stato]
  return <span className={`badge ${stato.classe}`}>{stato.testo}</span>
}

export function DataBox({ iso }) {
  const passata = new Date(iso) < new Date()
  return (
    <div className={`data-box${passata ? ' passata' : ''}`}>
      <div className="giorno">{f.giorno(iso)}</div>
      <div className="mese">{f.mese(iso)}</div>
    </div>
  )
}

export function Finestra({ titolo, onChiudi, children, piede, classe = '' }) {
  useEffect(() => {
    const suTasto = (e) => e.key === 'Escape' && onChiudi()
    window.addEventListener('keydown', suTasto)
    return () => window.removeEventListener('keydown', suTasto)
  }, [onChiudi])

  return (
    <div className="velo" onMouseDown={(e) => e.target === e.currentTarget && onChiudi()}>
      <div className={`finestra ${classe}`} role="dialog" aria-modal="true" aria-label={titolo}>
        <div className="testa non-stampare">
          <h2>{titolo}</h2>
          <button className="chiudi" onClick={onChiudi} aria-label="Chiudi">×</button>
        </div>
        <div className="corpo">{children}</div>
        {piede && <div className="piede non-stampare">{piede}</div>}
      </div>
    </div>
  )
}

export function Stat({ valore, etichetta, evidenza = false }) {
  return (
    <div className={`stat${evidenza ? ' evidenza' : ''}`}>
      <div className="valore">{valore ?? '—'}</div>
      <div className="etichetta">{etichetta}</div>
    </div>
  )
}

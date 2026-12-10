import { NavLink, Outlet, useLocation } from 'react-router-dom'
import { useEffect } from 'react'
import { useSessione } from '../sessione.jsx'
import { useDati } from '../hooks.js'
import { iniziali } from '../formato.js'
import { Logo } from './Ui.jsx'
import * as I from './Icone.jsx'

const MENU_PAZIENTE = [
  { a: '/paziente', testo: 'Home', icona: I.IconaCasa, esatto: true },
  { a: '/paziente/prenota', testo: 'Prenota una visita', icona: I.IconaPiu },
  { a: '/paziente/appuntamenti', testo: 'I miei appuntamenti', icona: I.IconaCalendario },
  { a: '/paziente/referti', testo: 'I miei referti', icona: I.IconaDocumento },
  { a: '/paziente/diario', testo: 'Diario della salute', icona: I.IconaCuore },
]

const MENU_MEDICO = [
  { a: '/medico', testo: 'Home', icona: I.IconaCasa, esatto: true },
  { a: '/medico/agenda', testo: 'Agenda', icona: I.IconaCalendario },
  { a: '/medico/disponibilita', testo: 'Disponibilità', icona: I.IconaOrologio },
  { a: '/medico/pazienti', testo: 'I miei pazienti', icona: I.IconaPersone },
  { a: '/medico/avvisi', testo: 'Avvisi', icona: I.IconaCampanella, contaAvvisi: true },
]

/** Struttura comune delle aree riservate: barra laterale di navigazione e contenuto della pagina. */
export default function Layout() {
  const { utente, esci } = useSessione()
  const medico = utente.ruolo === 'MEDICO'
  const menu = medico ? MENU_MEDICO : MENU_PAZIENTE
  const { pathname } = useLocation()
  // Il contatore degli avvisi si aggiorna a ogni cambio di pagina e quando
  // una pagina interna lo richiede (ad esempio dopo aver letto un avviso)
  const { dati: riepilogo, ricarica } = useDati(medico ? '/medico/riepilogo' : null)
  useEffect(() => {
    if (medico) ricarica()
  }, [pathname, medico, ricarica])

  return (
    <div className="app">
      <aside className="sidebar">
        <Logo />
        <nav className="nav" aria-label="Navigazione principale">
          {menu.map(({ a, testo, icona: Icona, esatto, contaAvvisi }) => (
            <NavLink key={a} to={a} end={esatto}>
              <Icona />
              {testo}
              {contaAvvisi && riepilogo?.avvisiNonLetti > 0 && (
                <span className="contatore">{riepilogo.avvisiNonLetti}</span>
              )}
            </NavLink>
          ))}
        </nav>
        <div className="utente">
          <div className="avatar">{iniziali(utente.nomeCompleto)}</div>
          <div className="testo-utente">
            <div className="nome">{utente.nomeCompleto}</div>
            <div className="ruolo">{medico ? utente.specializzazione : 'Paziente'}</div>
          </div>
          <button className="esci" onClick={esci} title="Esci" aria-label="Esci">
            <I.IconaEsci />
          </button>
        </div>
      </aside>
      <main className="contenuto">
        <Outlet context={{ aggiornaContatori: ricarica }} />
      </main>
    </div>
  )
}

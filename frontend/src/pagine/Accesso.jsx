import { useState } from 'react'
import { useSessione } from '../sessione.jsx'
import { Errore, Logo } from '../componenti/Ui.jsx'

// Account dimostrativi creati dal backend all'avvio (solo ambiente di sviluppo).
const ACCOUNT_DEMO = [
  { email: 'mario.rossi@example.com', password: 'Paziente2026!', nome: 'Mario Rossi', ruolo: 'Paziente iperteso in monitoraggio' },
  { email: 'elena.ferri@centromedico.example', password: 'Medico2026!', nome: 'Dott.ssa Elena Ferri', ruolo: 'Cardiologa' },
  { email: 'marco.bellini@centromedico.example', password: 'Medico2026!', nome: 'Dott. Marco Bellini', ruolo: 'Diabetologo' },
]

const REGISTRAZIONE_VUOTA = {
  nome: '', cognome: '', email: '', password: '', codiceFiscale: '', dataNascita: '', telefono: '',
}

export default function Accesso() {
  const { accedi, registrati } = useSessione()
  const [modalita, setModalita] = useState('accesso')
  const [credenziali, setCredenziali] = useState({ email: '', password: '' })
  const [nuovo, setNuovo] = useState(REGISTRAZIONE_VUOTA)
  const [errore, setErrore] = useState(null)
  const [invio, setInvio] = useState(false)

  const esegui = async (azione) => {
    setErrore(null)
    setInvio(true)
    try {
      await azione()
    } catch (e) {
      setErrore(e.message)
      setInvio(false)
    }
  }

  const suAccesso = (e) => {
    e.preventDefault()
    esegui(() => accedi(credenziali.email, credenziali.password))
  }

  const suRegistrazione = (e) => {
    e.preventDefault()
    esegui(() => registrati(nuovo))
  }

  const campoNuovo = (nome) => ({
    value: nuovo[nome],
    onChange: (e) => setNuovo({ ...nuovo, [nome]: e.target.value }),
  })

  return (
    <div className="accesso">
      <section className="presentazione">
        <Logo />
        <h1>La tua salute, sempre connessa al tuo medico.</h1>
        <p>
          WellMet è la piattaforma del Centro Medico Polispecialistico che accompagna i pazienti prima, durante e dopo la visita.
        </p>
        <ul className="punti">
          <li>Prenoti le visite in pochi clic, scegliendo specialista e orario</li>
          <li>Ricevi i referti online appena il medico li firma</li>
          <li>Registri pressione, glicemia e altri valori: il medico viene avvisato se qualcosa non va</li>
        </ul>
        <p className="piccolo">© Centro Medico Polispecialistico · Progetto dimostrativo</p>
      </section>

      <section className="modulo">
        <div className="card">
          {modalita === 'accesso' ? (
            <>
              <h1>Accedi</h1>
              <p className="tenue" style={{ margin: '6px 0 22px' }}>Area riservata a pazienti e medici del centro</p>
              <Errore messaggio={errore} />
              <form onSubmit={suAccesso}>
                <div className="campo">
                  <label htmlFor="email">Email</label>
                  <input id="email" type="email" autoComplete="username" required value={credenziali.email}
                    onChange={(e) => setCredenziali({ ...credenziali, email: e.target.value })} />
                </div>
                <div className="campo">
                  <label htmlFor="password">Password</label>
                  <input id="password" type="password" autoComplete="current-password" required value={credenziali.password}
                    onChange={(e) => setCredenziali({ ...credenziali, password: e.target.value })} />
                </div>
                <button className="btn pieno grande" disabled={invio}>{invio ? 'Accesso in corso…' : 'Accedi'}</button>
              </form>
              <p className="piccolo tenue mt" style={{ textAlign: 'center' }}>
                Nuovo paziente?{' '}
                <a href="#registrazione" onClick={(e) => { e.preventDefault(); setErrore(null); setModalita('registrazione') }}>
                  Crea il tuo account
                </a>
              </p>
              <div className="demo">
                <div className="piccolo tenue">Account dimostrativi (clicca per compilare):</div>
                {ACCOUNT_DEMO.map((a) => (
                  <button key={a.email} type="button" className="demo-btn"
                    onClick={() => setCredenziali({ email: a.email, password: a.password })}>
                    <span className="avatar">{a.nome.replace(/^Dott(\.ssa|\.) /, '').split(' ').map((p) => p[0]).join('')}</span>
                    <span><strong>{a.nome}</strong><br /><span className="piccolo tenue">{a.ruolo}</span></span>
                  </button>
                ))}
              </div>
            </>
          ) : (
            <>
              <h1>Registrati</h1>
              <p className="tenue" style={{ margin: '6px 0 22px' }}>Crea il tuo account paziente</p>
              <Errore messaggio={errore} />
              <form onSubmit={suRegistrazione}>
                <div className="form-riga">
                  <div className="campo"><label htmlFor="nome">Nome</label><input id="nome" required {...campoNuovo('nome')} /></div>
                  <div className="campo"><label htmlFor="cognome">Cognome</label><input id="cognome" required {...campoNuovo('cognome')} /></div>
                </div>
                <div className="campo">
                  <label htmlFor="cf">Codice fiscale</label>
                  <input id="cf" required maxLength={16} style={{ textTransform: 'uppercase' }} {...campoNuovo('codiceFiscale')} />
                </div>
                <div className="form-riga">
                  <div className="campo"><label htmlFor="nascita">Data di nascita</label><input id="nascita" type="date" required {...campoNuovo('dataNascita')} /></div>
                  <div className="campo"><label htmlFor="tel">Telefono</label><input id="tel" type="tel" {...campoNuovo('telefono')} /></div>
                </div>
                <div className="campo"><label htmlFor="remail">Email</label><input id="remail" type="email" required autoComplete="username" {...campoNuovo('email')} /></div>
                <div className="campo">
                  <label htmlFor="rpassword">Password</label>
                  <input id="rpassword" type="password" required minLength={8} autoComplete="new-password" {...campoNuovo('password')} />
                  <span className="aiuto">Almeno 8 caratteri</span>
                </div>
                <button className="btn pieno grande" disabled={invio}>{invio ? 'Registrazione…' : 'Crea account'}</button>
              </form>
              <p className="piccolo tenue mt" style={{ textAlign: 'center' }}>
                Hai già un account?{' '}
                <a href="#accesso" onClick={(e) => { e.preventDefault(); setErrore(null); setModalita('accesso') }}>Accedi</a>
              </p>
            </>
          )}
        </div>
      </section>
    </div>
  )
}

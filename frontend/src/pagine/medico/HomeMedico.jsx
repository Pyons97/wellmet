import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useDati } from '../../hooks.js'
import { useSessione } from '../../sessione.jsx'
import * as f from '../../formato.js'
import { Caricamento, Errore, Intestazione, Stat, StatoAppuntamento, Successo, Vuoto } from '../../componenti/Ui.jsx'
import ModuloReferto from '../../componenti/ModuloReferto.jsx'

export default function HomeMedico() {
  const { utente } = useSessione()
  const oggi = f.isoGiorno(new Date())
  const riepilogo = useDati('/medico/riepilogo')
  const agenda = useDati(`/medico/agenda?dal=${oggi}&al=${oggi}`)
  const avvisi = useDati('/medico/avvisi?soloNonLetti=true')
  const [daRefertare, setDaRefertare] = useState(null)
  const [messaggio, setMessaggio] = useState(null)
  const r = riepilogo.dati

  const visiteOggi = (agenda.dati ?? []).filter((a) => a.stato !== 'ANNULLATO')

  return (
    <>
      <Intestazione titolo={`${new Date().getHours() < 18 ? 'Buongiorno' : 'Buonasera'}, ${utente.nomeCompleto}`}
        sottotitolo={`${utente.specializzazione} · ${f.dataLunga(new Date())}`}>
        <Link className="btn secondario" to="/medico/disponibilita">Apri disponibilità</Link>
        <Link className="btn" to="/medico/agenda">Vai all'agenda</Link>
      </Intestazione>
      <Errore messaggio={riepilogo.errore || agenda.errore || avvisi.errore} />
      <Successo messaggio={messaggio} />

      <div className="griglia griglia-stat">
        <Stat valore={r?.visiteOggi} etichetta="Visite di oggi" />
        <Stat valore={r?.visiteDaRefertare} etichetta="Visite da refertare" evidenza={r?.visiteDaRefertare > 0} />
        <Stat valore={r?.avvisiNonLetti} etichetta="Avvisi da leggere" evidenza={r?.avvisiNonLetti > 0} />
        <Stat valore={r?.pazientiSeguiti} etichetta="Pazienti seguiti" />
        <Stat valore={r?.fasceLibereProssimi7Giorni} etichetta="Posti liberi nei prossimi 7 giorni" />
      </div>

      <div className="griglia griglia-2">
        <div className="card">
          <div className="card-titolo"><h2>Agenda di oggi</h2><Link to="/medico/agenda">Agenda completa</Link></div>
          {agenda.caricamento ? <Caricamento /> : visiteOggi.length === 0 ? (
            <Vuoto icona="☕">Nessuna visita in programma oggi.</Vuoto>
          ) : (
            <div className="lista">
              {visiteOggi.map((a) => {
                const iniziata = new Date(a.inizio) <= new Date()
                return (
                  <div className="voce" key={a.id}>
                    <div className="orario">{f.ora(a.inizio)}</div>
                    <div className="principale">
                      <div className="titolo"><Link to={`/medico/pazienti/${a.pazienteId}`}>{a.paziente}</Link></div>
                      <div className="piccolo tenue">{a.motivo || 'Nessun motivo indicato'}</div>
                    </div>
                    {a.stato === 'PRENOTATO' && iniziata
                      ? <button className="btn piccolo" onClick={() => setDaRefertare(a)}>Scrivi referto</button>
                      : <StatoAppuntamento appuntamento={a} />}
                  </div>
                )
              })}
            </div>
          )}
        </div>

        <div className="card">
          <div className="card-titolo"><h2>Avvisi da leggere</h2><Link to="/medico/avvisi">Tutti gli avvisi</Link></div>
          {avvisi.caricamento ? <Caricamento /> : !avvisi.dati?.length ? (
            <Vuoto icona="✅">Nessun nuovo avviso: i valori dei tuoi pazienti sono nella norma.</Vuoto>
          ) : (
            <div className="lista">
              {avvisi.dati.slice(0, 5).map((a) => (
                <div className="voce" key={a.id}>
                  <span className="badge rosso">!</span>
                  <div className="principale">
                    <div className="titolo"><Link to={`/medico/pazienti/${a.pazienteId}`}>{a.paziente}</Link></div>
                    <div className="piccolo">{a.messaggio}</div>
                    <div className="piccolo tenue">{f.dataOra(a.creatoIl)}</div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {daRefertare && (
        <ModuloReferto appuntamento={daRefertare} onChiudi={() => setDaRefertare(null)}
          onEmesso={() => {
            setMessaggio(`Referto emesso per ${daRefertare.paziente}.`)
            setDaRefertare(null)
            agenda.ricarica()
            riepilogo.ricarica()
          }} />
      )}
    </>
  )
}

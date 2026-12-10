import { Navigate, Route, Routes } from 'react-router-dom'
import { useSessione } from './sessione.jsx'
import Layout from './componenti/Layout.jsx'
import { Caricamento } from './componenti/Ui.jsx'
import Accesso from './pagine/Accesso.jsx'
import HomePaziente from './pagine/paziente/HomePaziente.jsx'
import Prenota from './pagine/paziente/Prenota.jsx'
import Appuntamenti from './pagine/paziente/Appuntamenti.jsx'
import Referti from './pagine/paziente/Referti.jsx'
import Diario from './pagine/paziente/Diario.jsx'
import HomeMedico from './pagine/medico/HomeMedico.jsx'
import Agenda from './pagine/medico/Agenda.jsx'
import Disponibilita from './pagine/medico/Disponibilita.jsx'
import Pazienti from './pagine/medico/Pazienti.jsx'
import SchedaPaziente from './pagine/medico/SchedaPaziente.jsx'
import Avvisi from './pagine/medico/Avvisi.jsx'

const homeDi = (utente) => (utente.ruolo === 'MEDICO' ? '/medico' : '/paziente')

/** Consente l'accesso solo all'utente autenticato con il ruolo richiesto. */
function AreaRiservata({ ruolo }) {
  const { utente } = useSessione()
  if (!utente) return <Navigate to="/accesso" replace />
  if (utente.ruolo !== ruolo) return <Navigate to={homeDi(utente)} replace />
  return <Layout />
}

export default function App() {
  const { utente, pronta } = useSessione()
  if (!pronta) return <Caricamento />

  return (
    <Routes>
      <Route path="/accesso" element={utente ? <Navigate to={homeDi(utente)} replace /> : <Accesso />} />

      <Route path="/paziente" element={<AreaRiservata ruolo="PAZIENTE" />}>
        <Route index element={<HomePaziente />} />
        <Route path="prenota" element={<Prenota />} />
        <Route path="appuntamenti" element={<Appuntamenti />} />
        <Route path="referti" element={<Referti />} />
        <Route path="diario" element={<Diario />} />
      </Route>

      <Route path="/medico" element={<AreaRiservata ruolo="MEDICO" />}>
        <Route index element={<HomeMedico />} />
        <Route path="agenda" element={<Agenda />} />
        <Route path="disponibilita" element={<Disponibilita />} />
        <Route path="pazienti" element={<Pazienti />} />
        <Route path="pazienti/:id" element={<SchedaPaziente />} />
        <Route path="avvisi" element={<Avvisi />} />
      </Route>

      <Route path="*" element={<Navigate to={utente ? homeDi(utente) : '/accesso'} replace />} />
    </Routes>
  )
}

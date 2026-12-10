import { useState } from 'react'
import { api } from '../api.js'
import * as f from '../formato.js'
import { Errore, Finestra } from './Ui.jsx'

/** Finestra con cui il medico chiude una visita scrivendo il referto. */
export default function ModuloReferto({ appuntamento, onChiudi, onEmesso }) {
  const [dati, setDati] = useState({ diagnosi: '', terapia: '', note: '' })
  const [errore, setErrore] = useState(null)
  const [invio, setInvio] = useState(false)

  const emetti = async () => {
    setErrore(null)
    setInvio(true)
    try {
      const referto = await api.post(`/medico/appuntamenti/${appuntamento.id}/referto`, dati)
      onEmesso(referto)
    } catch (e) {
      setErrore(e.message)
      setInvio(false)
    }
  }

  const campo = (nome) => ({ value: dati[nome], onChange: (e) => setDati({ ...dati, [nome]: e.target.value }) })

  return (
    <Finestra titolo="Referto di visita" onChiudi={onChiudi}
      piede={(
        <>
          <button className="btn secondario" onClick={onChiudi}>Annulla</button>
          <button className="btn" onClick={emetti} disabled={invio || !dati.diagnosi.trim()}>
            {invio ? 'Emissione…' : 'Emetti referto'}
          </button>
        </>
      )}>
      <div className="avviso info">
        <strong>{appuntamento.paziente}</strong> · visita del {f.dataOra(appuntamento.inizio)}
        {appuntamento.motivo && <><br />Motivo: {appuntamento.motivo}</>}
      </div>
      <Errore messaggio={errore} />
      <div className="campo">
        <label htmlFor="diagnosi">Diagnosi *</label>
        <textarea id="diagnosi" maxLength={2000} autoFocus {...campo('diagnosi')} />
      </div>
      <div className="campo">
        <label htmlFor="terapia">Terapia</label>
        <textarea id="terapia" maxLength={2000} {...campo('terapia')} />
      </div>
      <div className="campo">
        <label htmlFor="noteRef">Note e indicazioni per il paziente</label>
        <textarea id="noteRef" maxLength={2000} {...campo('note')} />
      </div>
      <p className="piccolo tenue">Una volta emesso, il referto è subito visibile al paziente e non è più modificabile.</p>
    </Finestra>
  )
}

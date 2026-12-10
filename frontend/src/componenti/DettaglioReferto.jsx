import * as f from '../formato.js'
import { Finestra, Logo } from './Ui.jsx'

/** Referto in formato documento, stampabile o salvabile in PDF dal browser. */
export default function DettaglioReferto({ referto, onChiudi }) {
  return (
    <Finestra
      titolo="Referto di visita"
      onChiudi={onChiudi}
      classe="stampabile"
      piede={(
        <>
          <button className="btn secondario" onClick={onChiudi}>Chiudi</button>
          <button className="btn" onClick={() => window.print()}>Stampa o salva in PDF</button>
        </>
      )}
    >
      <div className="referto">
        <div className="intestazione-referto">
          <Logo scuro />
          <div className="piccolo tenue" style={{ textAlign: 'right' }}>
            Referto n. {referto.id}<br />
            Emesso il {f.dataOra(referto.emessoIl)}
          </div>
        </div>
        <dl>
          <dt>Paziente</dt>
          <dd>{referto.paziente} · {referto.codiceFiscalePaziente}</dd>
          <dt>Visita</dt>
          <dd>{referto.specializzazione} · {f.dataOra(referto.dataVisita)}</dd>
          <dt>Medico</dt>
          <dd>{referto.medico}</dd>
          {referto.motivoVisita && (
            <>
              <dt>Motivo della visita</dt>
              <dd>{referto.motivoVisita}</dd>
            </>
          )}
        </dl>
        <div className="sezione">
          <h3>Diagnosi</h3>
          <p>{referto.diagnosi}</p>
        </div>
        {referto.terapia && (
          <div className="sezione">
            <h3>Terapia</h3>
            <p>{referto.terapia}</p>
          </div>
        )}
        {referto.note && (
          <div className="sezione">
            <h3>Note e indicazioni</h3>
            <p>{referto.note}</p>
          </div>
        )}
      </div>
    </Finestra>
  )
}

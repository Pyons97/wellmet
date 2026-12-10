import {
  CategoryScale, Chart as ChartJS, Filler, Legend, LinearScale, LineElement, PointElement, Tooltip,
} from 'chart.js'
import { Line } from 'react-chartjs-2'
import * as f from '../formato.js'

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, Tooltip, Legend, Filler)

const BRAND = '#0e7490'
const SECONDARIO = '#16a37a'
const PERICOLO = '#d23b3b'

/**
 * Andamento di uno o due parametri nel tempo (la pressione mostra sistolica e diastolica insieme).
 * Le soglie del medico sono disegnate come linee tratteggiate e i valori fuori soglia sono evidenziati in rosso.
 */
export default function GraficoParametro({ serie, soglie = [] }) {
  // Asse orizzontale comune: tutte le date delle misurazioni, in ordine
  const istanti = [...new Set(serie.flatMap((s) => s.misurazioni.map((m) => m.rilevataIl)))].sort()
  const etichette = istanti.map((i) => f.dataBreve(i))

  const colori = [BRAND, SECONDARIO]
  const datasets = serie.map((s, indice) => {
    const perIstante = new Map(s.misurazioni.map((m) => [m.rilevataIl, m]))
    const punti = istanti.map((i) => perIstante.get(i))
    return {
      label: s.etichetta,
      data: punti.map((m) => m?.valore ?? null),
      borderColor: colori[indice],
      backgroundColor: indice === 0 ? 'rgba(14,116,144,0.08)' : 'transparent',
      fill: indice === 0 && serie.length === 1,
      tension: 0.3,
      spanGaps: true,
      pointRadius: punti.map((m) => (m?.fuoriSoglia ? 5 : 2.5)),
      pointBackgroundColor: punti.map((m) => (m?.fuoriSoglia ? PERICOLO : colori[indice])),
      pointBorderColor: punti.map((m) => (m?.fuoriSoglia ? PERICOLO : colori[indice])),
    }
  })

  soglie.forEach((s) => {
    const nome = serie.length > 1 ? ` (${s.etichetta.split(' ').pop()})` : ''
    if (s.massimo != null) {
      datasets.push(lineaSoglia(`Limite massimo${nome}`, s.massimo, istanti.length))
    }
    if (s.minimo != null) {
      datasets.push(lineaSoglia(`Limite minimo${nome}`, s.minimo, istanti.length))
    }
  })

  const unita = serie[0]?.unita ?? ''
  const opzioni = {
    responsive: true,
    maintainAspectRatio: false,
    interaction: { mode: 'index', intersect: false },
    plugins: {
      legend: {
        position: 'bottom',
        labels: {
          usePointStyle: true,
          boxWidth: 8,
          font: { size: 12 },
          // In legenda il colore della serie (non quello del primo punto); le soglie sono raggruppate in una sola voce
          generateLabels: (grafico) => {
            const voci = grafico.data.datasets.map((ds, i) => ({
              text: ds.label, fillStyle: ds.borderColor, strokeStyle: ds.borderColor, lineWidth: 0,
              pointStyle: 'circle', hidden: !grafico.isDatasetVisible(i), datasetIndex: i,
            })).filter((v) => !v.text.startsWith('Limite'))
            if (soglie.length) {
              voci.push({ text: 'Limiti impostati dal medico', fillStyle: PERICOLO, strokeStyle: PERICOLO, lineWidth: 0, pointStyle: 'line' })
            }
            return voci
          },
        },
        onClick: () => {},
      },
      tooltip: {
        callbacks: { label: (c) => (c.raw == null ? null : `${c.dataset.label}: ${f.numero(c.raw)} ${unita}`) },
      },
    },
    scales: {
      x: { grid: { display: false }, ticks: { maxRotation: 0, autoSkipPadding: 18, font: { size: 11 } } },
      y: { grid: { color: '#edf2f4' }, title: { display: true, text: unita }, ticks: { font: { size: 11 } } },
    },
  }

  return (
    <div className="grafico">
      <Line data={{ labels: etichette, datasets }} options={opzioni} />
    </div>
  )
}

function lineaSoglia(etichetta, valore, lunghezza) {
  return {
    label: etichetta,
    data: Array(lunghezza).fill(valore),
    borderColor: 'rgba(210,59,59,0.55)',
    borderDash: [6, 5],
    borderWidth: 1.5,
    pointRadius: 0,
    pointHitRadius: 0,
    fill: false,
  }
}

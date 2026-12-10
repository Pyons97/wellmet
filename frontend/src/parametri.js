// Raggruppamento dei parametri per la visualizzazione: la pressione arteriosa
// è registrata come due valori (sistolica e diastolica) ma si legge e si inserisce insieme.

export const GRUPPI = [
  { chiave: 'PRESSIONE', etichetta: 'Pressione arteriosa', unita: 'mmHg', tipi: ['PRESSIONE_SISTOLICA', 'PRESSIONE_DIASTOLICA'] },
  { chiave: 'FREQUENZA_CARDIACA', etichetta: 'Frequenza cardiaca', unita: 'bpm', tipi: ['FREQUENZA_CARDIACA'] },
  { chiave: 'GLICEMIA', etichetta: 'Glicemia', unita: 'mg/dL', tipi: ['GLICEMIA'] },
  { chiave: 'PESO', etichetta: 'Peso', unita: 'kg', tipi: ['PESO'] },
  { chiave: 'SATURAZIONE', etichetta: 'Saturazione ossigeno', unita: '%', tipi: ['SATURAZIONE'] },
  { chiave: 'TEMPERATURA', etichetta: 'Temperatura corporea', unita: '°C', tipi: ['TEMPERATURA'] },
]

export const gruppoDi = (chiave) => GRUPPI.find((g) => g.chiave === chiave)

/** Serie per il grafico di un gruppo: una per ciascun tipo, con le relative misurazioni. */
export function serieDelGruppo(gruppo, misurazioni) {
  return gruppo.tipi.map((tipo) => {
    const elenco = misurazioni.filter((m) => m.tipo === tipo)
    return { tipo, etichetta: elenco[0]?.etichetta ?? tipo, unita: gruppo.unita, misurazioni: elenco }
  }).filter((s) => s.misurazioni.length > 0)
}

/** Ultimo valore registrato per un gruppo (per la pressione, la coppia sistolica/diastolica). */
export function ultimoValore(gruppo, misurazioni) {
  const ultime = gruppo.tipi.map((tipo) => misurazioni.filter((m) => m.tipo === tipo).at(-1)).filter(Boolean)
  if (ultime.length === 0) return null
  return {
    testo: ultime.map((m) => Number(m.valore).toLocaleString('it-IT', { maximumFractionDigits: 1 })).join('/'),
    rilevataIl: ultime[0].rilevataIl,
    fuoriSoglia: ultime.some((m) => m.fuoriSoglia),
  }
}

/** Gruppi per cui esistono misurazioni (o soglie), nell'ordine standard. */
export const gruppiPresenti = (misurazioni) =>
  GRUPPI.filter((g) => misurazioni.some((m) => g.tipi.includes(m.tipo)))

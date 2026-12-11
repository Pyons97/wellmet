// Funzioni di formattazione di date e numeri in italiano.

const LOCALE = 'it-IT'

export const data = (iso) =>
  iso ? new Date(iso).toLocaleDateString(LOCALE, { day: '2-digit', month: '2-digit', year: 'numeric' }) : '—'

export const dataBreve = (iso) =>
  new Date(iso).toLocaleDateString(LOCALE, { weekday: 'short', day: 'numeric', month: 'short' })

export const dataLunga = (iso) =>
  new Date(iso).toLocaleDateString(LOCALE, { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })

export const ora = (iso) => new Date(iso).toLocaleTimeString(LOCALE, { hour: '2-digit', minute: '2-digit' })

export const dataOra = (iso) => (iso ? `${data(iso)} alle ${ora(iso)}` : '—')

export const giorno = (iso) => new Date(iso).getDate()

export const mese = (iso) => new Date(iso).toLocaleDateString(LOCALE, { month: 'short' }).replace('.', '')

export const numero = (valore) =>
  valore == null ? '—' : Number(valore).toLocaleString(LOCALE, { maximumFractionDigits: 1 })

const due = (n) => String(n).padStart(2, '0')

/** Data locale nel formato AAAA-MM-GG, come richiesto dalle API. */
export const isoGiorno = (d) => `${d.getFullYear()}-${due(d.getMonth() + 1)}-${due(d.getDate())}`

/** Data e ora locali nel formato AAAA-MM-GGTHH:MM, per i campi datetime-local. */
export const isoDataOra = (d) => `${isoGiorno(d)}T${due(d.getHours())}:${due(d.getMinutes())}`

export const aggiungiGiorni = (d, n) => {
  const copia = new Date(d)
  copia.setDate(copia.getDate() + n)
  return copia
}

export const stessoGiorno = (a, b) => isoGiorno(new Date(a)) === isoGiorno(new Date(b))

// Saluto in base all'ora, uguale nelle home del paziente e del medico
export const saluto = (d = new Date()) => {
  const h = d.getHours()
  return h < 13 ? 'Buongiorno' : h < 18 ? 'Buon pomeriggio' : 'Buonasera'
}

export const iniziali = (nome = '') =>
  nome.replace(/^Dott(\.ssa|\.)\s*/, '').split(' ').filter(Boolean).slice(0, 2).map((p) => p[0]).join('').toUpperCase()

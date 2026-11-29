import type { Jahrgangsstufe } from './profil'

export type Rechenart = 'plus' | 'minus' | 'mal' | 'geteilt'

export const RECHENARTEN: readonly Rechenart[] = ['plus', 'minus', 'mal', 'geteilt']
export const ZAHLENRAEUME = [10, 20, 100, 1000] as const
export type Zahlenraum = (typeof ZAHLENRAEUME)[number]

export const ZEICHEN: Record<Rechenart, string> = { plus: '+', minus: '−', mal: '·', geteilt: ':' }
export const NAME: Record<Rechenart, string> = { plus: 'Plus', minus: 'Minus', mal: 'Mal', geteilt: 'Geteilt' }
export const FACHBEGRIFF: Record<Rechenart, string> = {
  plus: 'Addition',
  minus: 'Subtraktion',
  mal: 'Multiplikation',
  geteilt: 'Division',
}

/** Höchster Wert für einen Faktor bei Mal und für den Teiler bei Geteilt. */
const EINMALEINS = 10

export interface Aufgabe {
  a: number
  b: number
  rechenart: Rechenart
}

/** Liefert eine Zufallszahl in [0, 1), wie `Math.random`. */
export type Zufall = () => number

function zufallszahl(von: number, bis: number, zufall: Zufall): number {
  return von + Math.floor(zufall() * (bis - von + 1))
}

function mischen<T>(liste: T[], zufall: Zufall): T[] {
  const ergebnis = [...liste]
  for (let i = ergebnis.length - 1; i > 0; i--) {
    const j = zufallszahl(0, i, zufall)
    ;[ergebnis[i], ergebnis[j]] = [ergebnis[j], ergebnis[i]]
  }
  return ergebnis
}

export function ergebnis({ a, b, rechenart }: Aufgabe): number {
  switch (rechenart) {
    case 'plus':
      return a + b
    case 'minus':
      return a - b
    case 'mal':
      return a * b
    case 'geteilt':
      return a / b
  }
}

export function aufgabenText({ a, b, rechenart }: Aufgabe): string {
  return `${a} ${ZEICHEN[rechenart]} ${b} = ?`
}

export function istRichtig(aufgabe: Aufgabe, antwort: number): boolean {
  return ergebnis(aufgabe) === antwort
}

export function istGueltig({ a, b, rechenart }: Aufgabe, n: number): boolean {
  if (!Number.isInteger(a) || !Number.isInteger(b) || a < 0 || b < 0) return false
  switch (rechenart) {
    case 'plus':
      return a + b <= n
    case 'minus':
      return b <= a && a <= n
    case 'mal':
      return a * b <= n && Math.min(a, b) <= EINMALEINS
    case 'geteilt':
      return b >= 1 && b <= EINMALEINS && a <= n && a % b === 0
  }
}

export function erzeugeAufgabe(rechenart: Rechenart, n: Zahlenraum, zufall: Zufall = Math.random): Aufgabe {
  switch (rechenart) {
    case 'plus': {
      const summe = zufallszahl(1, n, zufall)
      const a = zufallszahl(0, summe, zufall)
      return { a, b: summe - a, rechenart }
    }
    case 'minus': {
      const a = zufallszahl(1, n, zufall)
      return { a, b: zufallszahl(0, a, zufall), rechenart }
    }
    case 'mal': {
      const klein = zufallszahl(1, Math.min(EINMALEINS, n), zufall)
      const gross = zufallszahl(1, Math.floor(n / klein), zufall)
      return zufall() < 0.5 ? { a: klein, b: gross, rechenart } : { a: gross, b: klein, rechenart }
    }
    case 'geteilt': {
      const b = zufallszahl(1, Math.min(EINMALEINS, n), zufall)
      const q = zufallszahl(1, Math.floor(n / b), zufall)
      return { a: b * q, b, rechenart }
    }
  }
}

/** Rechenarten ohne Doppelte in fester Reihenfolge: Plus, Minus, Mal, Geteilt. */
export function sortiereRechenarten(rechenarten: Iterable<Rechenart>): Rechenart[] {
  const menge = new Set(rechenarten)
  return RECHENARTEN.filter((r) => menge.has(r))
}

/** z. B. „Plus“, „Plus und Minus“, „Plus, Minus und Mal“ */
export function rechenartenText(rechenarten: readonly Rechenart[]): string {
  const namen = sortiereRechenarten(rechenarten).map((r) => NAME[r])
  return namen.length === 1 ? namen[0] : `${namen.slice(0, -1).join(', ')} und ${namen[namen.length - 1]}`
}

/** Aufgabe mit einer zufällig gewählten Rechenart aus der Auswahl. */
export function erzeugeGemischteAufgabe(rechenarten: readonly Rechenart[], n: Zahlenraum, zufall: Zufall = Math.random): Aufgabe {
  return erzeugeAufgabe(rechenarten[zufallszahl(0, rechenarten.length - 1, zufall)], n, zufall)
}

/** Drei verschiedene Antworten zwischen 0 und n, darunter das richtige Ergebnis. */
export function antwortmoeglichkeiten(aufgabe: Aufgabe, n: Zahlenraum, zufall: Zufall = Math.random): number[] {
  const richtig = ergebnis(aufgabe)
  const abstaende = n >= 100 ? [1, 2, 10] : [1, 2]
  const kandidaten = abstaende.flatMap((d) => [richtig - d, richtig + d]).filter((z) => z >= 0 && z <= n)
  const falsch = mischen([...new Set(kandidaten)], zufall).slice(0, 2)
  return mischen([richtig, ...falsch], zufall)
}

/** Wie das Kind antwortet: aus drei Antworten auswählen oder auf dem Zahlenfeld eintippen. */
export type Antwortart = 'auswahl' | 'eingabe'
export const ANTWORTARTEN: readonly Antwortart[] = ['auswahl', 'eingabe']

/** Höchstzahl der Ziffern bei der Eingabe, z. B. 4 für den Zahlenraum bis 1000. */
export function maxStellen(n: Zahlenraum): number {
  return String(n).length
}

/** Hängt eine Ziffer an die Eingabe an: ohne führende Null und höchstens so lang wie der Zahlenraum. */
export function zifferAnhaengen(eingabe: string, ziffer: number, n: Zahlenraum): string {
  const neu = eingabe === '0' ? String(ziffer) : eingabe + ziffer
  return neu.length <= maxStellen(n) ? neu : eingabe
}

/** Vorgewählter Zahlenraum je Jahrgang. */
export function zahlenraumFuer(stufe: Jahrgangsstufe): Zahlenraum {
  return stufe === 1 ? 20 : stufe === 2 ? 100 : 1000
}

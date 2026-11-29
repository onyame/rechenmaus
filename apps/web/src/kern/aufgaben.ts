export type Rechenart = 'plus' | 'minus'

export interface Aufgabe {
  a: number
  b: number
  rechenart: Rechenart
}

export function ergebnis(aufgabe: Aufgabe): number {
  return aufgabe.rechenart === 'plus' ? aufgabe.a + aufgabe.b : aufgabe.a - aufgabe.b
}

export function istRichtig(aufgabe: Aufgabe, antwort: number): boolean {
  return ergebnis(aufgabe) === antwort
}

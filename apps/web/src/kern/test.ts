import { ergebnis, istRichtig, NAME, RECHENARTEN, ZEICHEN, ZAHLENRAEUME, type Aufgabe, type Rechenart, type Zahlenraum } from './aufgaben'
import { frontmatter, minutenText, yamlText } from './markdown'
import type { Profil } from './profil'

export const ANZAHLEN = [5, 10, 20, 30] as const
export const ZEITEN_MINUTEN = [1, 2, 5, 10] as const

export type Plattform = 'web' | 'android' | 'ios' | 'watchos'

export interface Eintrag {
  aufgabe: Aufgabe
  /** `undefined`, wenn die Zeit vorher abgelaufen ist */
  antwort?: number
  sekunden?: number
}

export interface Testergebnis {
  kindId: string
  anzeigename: string
  /** Zeitpunkt mit Zeitzone, z. B. `2026-11-29T10:15:30+01:00` */
  beginn: string
  rechenart: Rechenart
  zahlenraum: Zahlenraum
  zeitSekunden: number
  dauerSekunden: number
  plattform: Plattform
  eintraege: Eintrag[]
}

export interface Zusammenfassung {
  beginn: string
  rechenart: Rechenart
  zahlenraum: Zahlenraum
  aufgaben: number
  richtig: number
  falsch: number
  offen: number
  zeitSekunden: number
  dauerSekunden: number
}

export type Bewertung = 'richtig' | 'falsch' | 'offen'

export function bewertung(eintrag: Eintrag): Bewertung {
  if (eintrag.antwort === undefined) return 'offen'
  return istRichtig(eintrag.aufgabe, eintrag.antwort) ? 'richtig' : 'falsch'
}

export const BEWERTUNGSZEICHEN: Record<Bewertung, string> = { richtig: '✅', falsch: '❌', offen: '⏰' }

export function zusammenfassen(test: Testergebnis): Zusammenfassung {
  const zaehle = (b: Bewertung) => test.eintraege.filter((e) => bewertung(e) === b).length
  return {
    beginn: test.beginn,
    rechenart: test.rechenart,
    zahlenraum: test.zahlenraum,
    aufgaben: test.eintraege.length,
    richtig: zaehle('richtig'),
    falsch: zaehle('falsch'),
    offen: zaehle('offen'),
    zeitSekunden: test.zeitSekunden,
    dauerSekunden: test.dauerSekunden,
  }
}

export function neuerTest(profil: Profil, beginn: string, rechenart: Rechenart, zahlenraum: Zahlenraum, zeitSekunden: number): Testergebnis {
  return { kindId: profil.id, anzeigename: profil.anzeigename, beginn, rechenart, zahlenraum, zeitSekunden, dauerSekunden: 0, plattform: 'web', eintraege: [] }
}

/** z. B. `2026-11-29-101530-web.md` */
export function testDateiname(test: Testergebnis): string {
  const b = test.beginn
  return `${b.slice(0, 10)}-${b.slice(11, 13)}${b.slice(14, 16)}${b.slice(17, 19)}-${test.plattform}.md`
}

/** z. B. `29.11.2026 um 10:15` */
export function datumText(beginn: string): string {
  return `${beginn.slice(8, 10)}.${beginn.slice(5, 7)}.${beginn.slice(0, 4)} um ${beginn.slice(11, 16)}`
}

export function testAlsMarkdown(test: Testergebnis): string {
  const z = zusammenfassen(test)
  const link = `[[Kinder/${test.kindId}/Profil|${test.anzeigename}]]`
  const zeilen = [
    '---',
    'typ: test',
    'format_version: 1',
    `kind: ${yamlText(link)}`,
    `beginn: ${test.beginn}`,
    `rechenart: ${test.rechenart}`,
    `zahlenraum: ${test.zahlenraum}`,
    `aufgaben: ${z.aufgaben}`,
    `richtig: ${z.richtig}`,
    `falsch: ${z.falsch}`,
    `offen: ${z.offen}`,
    `zeit_sekunden: ${test.zeitSekunden}`,
    `dauer_sekunden: ${test.dauerSekunden}`,
    `plattform: ${test.plattform}`,
    'tags:',
    '  - rechenmaus/test',
    '---',
    '',
    `# 📝 Test am ${datumText(test.beginn)}`,
    '',
    `${link} hat ${z.richtig} von ${z.aufgaben} Aufgaben richtig gelöst.`,
    '',
    `- **Aufgaben:** ${NAME[test.rechenart]} bis ${test.zahlenraum}`,
    `- **Zeit:** ${minutenText(test.dauerSekunden)} von ${minutenText(test.zeitSekunden)} Minuten`,
    '',
    '| Nr. | Aufgabe | Antwort | Bewertung | Zeit (s) |',
    '|---|---|---|---|---|',
    ...test.eintraege.map((e, i) => {
      const { a, b, rechenart } = e.aufgabe
      return `| ${i + 1} | ${a} ${ZEICHEN[rechenart]} ${b} = ${ergebnis(e.aufgabe)} | ${e.antwort ?? '–'} | ${BEWERTUNGSZEICHEN[bewertung(e)]} | ${e.sekunden ?? '–'} |`
    }),
  ]
  return zeilen.join('\n') + '\n'
}

/** Liest die Zusammenfassung aus der Frontmatter. `undefined`, wenn die Datei kein Test ist. */
export function zusammenfassungAusMarkdown(markdown: string): Zusammenfassung | undefined {
  const w = frontmatter(markdown)
  if (!w || w.get('typ') !== 'test') return undefined
  const zahl = (k: string) => Number(w.get(k))
  const rechenart = w.get('rechenart') as Rechenart
  const zahlenraum = zahl('zahlenraum') as Zahlenraum
  const beginn = w.get('beginn')
  if (!beginn || !RECHENARTEN.includes(rechenart) || !ZAHLENRAEUME.includes(zahlenraum)) return undefined
  const z: Zusammenfassung = {
    beginn,
    rechenart,
    zahlenraum,
    aufgaben: zahl('aufgaben'),
    richtig: zahl('richtig'),
    falsch: zahl('falsch'),
    offen: zahl('offen'),
    zeitSekunden: zahl('zeit_sekunden'),
    dauerSekunden: zahl('dauer_sekunden'),
  }
  return Object.values(z).every((v) => typeof v === 'string' || Number.isInteger(v)) ? z : undefined
}

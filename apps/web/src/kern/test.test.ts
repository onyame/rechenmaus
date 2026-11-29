import { describe, expect, it } from 'vitest'
import testfaelle from '../../../../shared/inhalte/testfaelle/test.json'
import type { Rechenart, Zahlenraum } from './aufgaben'
import { minutenText, zeitstempel } from './markdown'
import { ANZAHLEN, testAlsMarkdown, testDateiname, ZEITEN_MINUTEN, zusammenfassen, zusammenfassungAusMarkdown, type Plattform, type Testergebnis } from './test'

function ausEingabe(e: (typeof testfaelle.faelle)[number]['eingabe']): Testergebnis {
  const rechenart = e.rechenart as Rechenart
  return {
    kindId: e.kind_id,
    anzeigename: e.anzeigename,
    beginn: e.beginn,
    rechenart,
    zahlenraum: e.zahlenraum as Zahlenraum,
    zeitSekunden: e.zeit_sekunden,
    dauerSekunden: e.dauer_sekunden,
    plattform: e.plattform as Plattform,
    eintraege: e.eintraege.map((x) => ({
      aufgabe: { a: x.a, b: x.b, rechenart },
      antwort: x.antwort ?? undefined,
      sekunden: x.sekunden ?? undefined,
    })),
  }
}

describe('test (gemeinsame Testfälle)', () => {
  it('bietet dieselben Anzahlen und Zeiten an', () => {
    expect([...ANZAHLEN]).toEqual(testfaelle.anzahlen)
    expect([...ZEITEN_MINUTEN]).toEqual(testfaelle.zeiten_minuten)
  })

  for (const fall of testfaelle.faelle) {
    it(fall.dateiname, () => {
      const test = ausEingabe(fall.eingabe)
      const z = fall.zusammenfassung
      const erwartet = {
        beginn: z.beginn,
        rechenart: z.rechenart,
        zahlenraum: z.zahlenraum,
        aufgaben: z.aufgaben,
        richtig: z.richtig,
        falsch: z.falsch,
        offen: z.offen,
        zeitSekunden: z.zeit_sekunden,
        dauerSekunden: z.dauer_sekunden,
      }
      expect(testDateiname(test)).toBe(fall.dateiname)
      expect(testAlsMarkdown(test)).toBe(fall.markdown)
      expect(zusammenfassen(test)).toEqual(erwartet)
      expect(zusammenfassungAusMarkdown(fall.markdown)).toEqual(erwartet)
    })
  }

  it('erkennt Dateien, die kein Test sind', () => {
    expect(zusammenfassungAusMarkdown(testfaelle.faelle[0].markdown.replace('typ: test', 'typ: kind'))).toBeUndefined()
  })
})

describe('markdown', () => {
  it('schreibt Zeitstempel mit Zeitzone', () => {
    expect(zeitstempel(new Date(2026, 10, 29, 10, 15, 30))).toMatch(/^2026-11-29T10:15:30[+-]\d\d:\d\d$/)
  })

  it('schreibt Minuten', () => {
    expect(minutenText(245)).toBe('4:05')
    expect(minutenText(60)).toBe('1:00')
  })
})

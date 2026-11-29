import { describe, expect, it } from 'vitest'
import testfaelle from '../../../../shared/inhalte/testfaelle/aufgaben.json'
import {
  antwortmoeglichkeiten,
  maxStellen,
  zifferAnhaengen,
  erzeugeGemischteAufgabe,
  rechenartenText,
  sortiereRechenarten,
  aufgabenText,
  ergebnis,
  erzeugeAufgabe,
  FACHBEGRIFF,
  istGueltig,
  istRichtig,
  NAME,
  RECHENARTEN,
  ZAHLENRAEUME,
  ZEICHEN,
  type Rechenart,
} from './aufgaben'

describe('aufgaben (gemeinsame Testfälle)', () => {
  it('bietet dieselben Rechenarten und Zahlenräume an', () => {
    expect(RECHENARTEN).toEqual(testfaelle.rechenarten.map((r) => r.id))
    for (const r of testfaelle.rechenarten) {
      const id = r.id as Rechenart
      expect([ZEICHEN[id], NAME[id], FACHBEGRIFF[id]]).toEqual([r.zeichen, r.name, r.fachbegriff])
    }
    expect([...ZAHLENRAEUME]).toEqual(testfaelle.zahlenraeume)
  })

  for (const fall of testfaelle.ergebnisse) {
    it(`rechnet ${fall.text}`, () => {
      const aufgabe = { a: fall.a, b: fall.b, rechenart: fall.rechenart as Rechenart }
      expect(ergebnis(aufgabe)).toBe(fall.ergebnis)
      expect(aufgabenText(aufgabe)).toBe(fall.text)
      expect(istRichtig(aufgabe, fall.ergebnis)).toBe(true)
      expect(istRichtig(aufgabe, fall.ergebnis + 1)).toBe(false)
    })
  }

  for (const fall of testfaelle.gueltigkeit) {
    it(`${fall.a} ${fall.rechenart} ${fall.b} bis ${fall.zahlenraum}: ${fall.gueltig ? 'gültig' : 'ungültig'}`, () => {
      expect(istGueltig({ a: fall.a, b: fall.b, rechenart: fall.rechenart as Rechenart }, fall.zahlenraum)).toBe(fall.gueltig)
    })
  }
})

describe('Eingabe auf dem Zahlenfeld', () => {
  it('begrenzt die Stellen auf den Zahlenraum', () => {
    expect(maxStellen(10)).toBe(2)
    expect(maxStellen(1000)).toBe(4)
    expect(zifferAnhaengen('1', 2, 20)).toBe('12')
    expect(zifferAnhaengen('12', 3, 20)).toBe('12')
    expect(zifferAnhaengen('999', 9, 1000)).toBe('9999')
  })

  it('schreibt keine führende Null', () => {
    expect(zifferAnhaengen('', 0, 10)).toBe('0')
    expect(zifferAnhaengen('0', 7, 10)).toBe('7')
    expect(zifferAnhaengen('0', 0, 10)).toBe('0')
  })
})

describe('mehrere Rechenarten', () => {
  it('sortiert und beschreibt die Auswahl', () => {
    expect(sortiereRechenarten(['geteilt', 'plus', 'geteilt'])).toEqual(['plus', 'geteilt'])
    expect(rechenartenText(['plus'])).toBe('Plus')
    expect(rechenartenText(['minus', 'plus'])).toBe('Plus und Minus')
    expect(rechenartenText(['geteilt', 'plus', 'mal'])).toBe('Plus, Mal und Geteilt')
  })

  it('mischt nur die gewählten Rechenarten und nutzt alle', () => {
    const gesehen = new Set<Rechenart>()
    for (let i = 0; i < 500; i++) {
      const aufgabe = erzeugeGemischteAufgabe(['minus', 'mal'], 100)
      expect(['minus', 'mal']).toContain(aufgabe.rechenart)
      expect(istGueltig(aufgabe, 100)).toBe(true)
      gesehen.add(aufgabe.rechenart)
    }
    expect(gesehen.size).toBe(2)
  })
})

describe('zufällige Aufgaben', () => {
  for (const rechenart of RECHENARTEN) {
    for (const n of ZAHLENRAEUME) {
      it(`${rechenart} bis ${n}: gültig, mit drei passenden Antworten`, () => {
        for (let i = 0; i < 500; i++) {
          const aufgabe = erzeugeAufgabe(rechenart, n)
          expect(istGueltig(aufgabe, n), JSON.stringify(aufgabe)).toBe(true)

          const antworten = antwortmoeglichkeiten(aufgabe, n)
          expect(antworten).toHaveLength(3)
          expect(new Set(antworten).size).toBe(3)
          expect(antworten).toContain(ergebnis(aufgabe))
          expect(antworten.every((z) => z >= 0 && z <= n)).toBe(true)
        }
      })
    }
  }
})

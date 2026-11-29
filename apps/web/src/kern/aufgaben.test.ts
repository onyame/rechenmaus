import { describe, expect, it } from 'vitest'
import { ergebnis, istRichtig } from './aufgaben'

describe('aufgaben', () => {
  it('rechnet plus und minus', () => {
    expect(ergebnis({ a: 3, b: 4, rechenart: 'plus' })).toBe(7)
    expect(ergebnis({ a: 9, b: 5, rechenart: 'minus' })).toBe(4)
  })

  it('prüft die Antwort', () => {
    expect(istRichtig({ a: 2, b: 2, rechenart: 'plus' }, 4)).toBe(true)
    expect(istRichtig({ a: 2, b: 2, rechenart: 'plus' }, 5)).toBe(false)
  })
})

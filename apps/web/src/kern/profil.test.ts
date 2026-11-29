import { describe, expect, it } from 'vitest'
import testfaelle from '../../../../shared/inhalte/testfaelle/profil.json'
import { erstelleProfil, jahrgangsname, profilAlsMarkdown, profilAusMarkdown, type Jahrgangsstufe } from './profil'

describe('profil (gemeinsame Testfälle)', () => {
  for (const fall of testfaelle.faelle) {
    it(`„${fall.eingabe}“, Klasse ${fall.jahrgangsstufe}`, () => {
      const profil = erstelleProfil(fall.eingabe, fall.jahrgangsstufe as Jahrgangsstufe, testfaelle.erstellt)
      expect(profil.anzeigename).toBe(fall.anzeigename)
      expect(profil.id).toBe(fall.id)
      expect(jahrgangsname(profil.jahrgangsstufe)).toBe(fall.jahrgangsname)
      expect(profilAlsMarkdown(profil)).toBe(fall.markdown)
      expect(profilAusMarkdown(fall.markdown)).toEqual(profil)
    })
  }

  it('lehnt Dateien ohne Profil ab', () => {
    expect(profilAusMarkdown('# Notiz\n')).toBeUndefined()
  })
})

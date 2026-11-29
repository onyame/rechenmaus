import { useState } from 'react'
import { bereinigeName, erstelleProfil, jahrgangsname, JAHRGANGSSTUFEN, MAX_NAMENSLAENGE, type Jahrgangsstufe, type Profil } from './kern/profil'

const heute = () => new Date().toLocaleDateString('sv-SE')

export function Anmeldung({ fertig }: { fertig: (profil: Profil) => void }) {
  const [name, setName] = useState('')
  const [stufe, setStufe] = useState<Jahrgangsstufe>()
  const bereit = bereinigeName(name) !== '' && stufe !== undefined

  return (
    <main className="anmeldung">
      <img className="logo-gross" src="/kgs-logo-lila-512.png" alt="Logo der KGS Mainzer Straße" />
      <h1>Hallo! 🐭</h1>

      <section className="karte">

      <label className="frage" htmlFor="name">
        ✏️ Wie heißt du?
      </label>
      <input
        id="name"
        className="name"
        value={name}
        maxLength={MAX_NAMENSLAENGE}
        autoComplete="off"
        onChange={(e) => setName(e.target.value)}
      />

      <p className="frage">🎒 In welche Klasse gehst du?</p>
      <div className="antworten">
        {JAHRGANGSSTUFEN.map((s) => (
          <button key={s} className={s === stufe ? 'wahl gewaehlt' : 'wahl'} aria-pressed={s === stufe} onClick={() => setStufe(s)}>
            {s}
            <span className="jahrgang">{jahrgangsname(s)}</span>
          </button>
        ))}
      </div>

      </section>

      <button className="los" disabled={!bereit} onClick={() => stufe && fertig(erstelleProfil(name, stufe, heute()))}>
        Los geht's! ▶️
      </button>
    </main>
  )
}

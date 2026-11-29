import { useState } from 'react'
import { NAME, RECHENARTEN, ZAHLENRAEUME, ZEICHEN, zahlenraumFuer, type Rechenart, type Zahlenraum } from './kern/aufgaben'
import type { Profil } from './kern/profil'

export function Auswahl({ profil, los }: { profil: Profil; los: (rechenart: Rechenart, zahlenraum: Zahlenraum) => void }) {
  const [rechenart, setRechenart] = useState<Rechenart>('plus')
  const [zahlenraum, setZahlenraum] = useState<Zahlenraum>(zahlenraumFuer(profil.jahrgangsstufe))

  return (
    <main className="anmeldung">
      <h1>🐭 Hallo {profil.anzeigename}!</h1>

      <p className="frage">🧮 Was möchtest du rechnen?</p>
      <div className="antworten">
        {RECHENARTEN.map((r) => (
          <button key={r} className={r === rechenart ? 'gewaehlt' : ''} aria-pressed={r === rechenart} onClick={() => setRechenart(r)}>
            {ZEICHEN[r]}
            <span className="jahrgang">{NAME[r]}</span>
          </button>
        ))}
      </div>

      <p className="frage">🔢 Bis zu welcher Zahl?</p>
      <div className="antworten">
        {ZAHLENRAEUME.map((n) => (
          <button key={n} className={n === zahlenraum ? 'gewaehlt' : ''} aria-pressed={n === zahlenraum} onClick={() => setZahlenraum(n)}>
            <span className="jahrgang">bis</span>
            {n}
          </button>
        ))}
      </div>

      <button className="los" onClick={() => los(rechenart, zahlenraum)}>
        Los geht's! ▶️
      </button>
    </main>
  )
}

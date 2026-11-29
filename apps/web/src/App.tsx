import { useEffect, useState } from 'react'
import { Anmeldung } from './Anmeldung'
import { istRichtig, type Aufgabe } from './kern/aufgaben'
import type { Profil } from './kern/profil'
import { profilLaden, profilSpeichern } from './kern/speicher'

const aufgabe: Aufgabe = { a: 3, b: 4, rechenart: 'plus' }
const antworten = [6, 7, 8]

function App() {
  const [profil, setProfil] = useState<Profil | null>()
  const [rueckmeldung, setRueckmeldung] = useState('')

  useEffect(() => {
    profilLaden().then((p) => setProfil(p ?? null))
  }, [])

  if (profil === undefined) return null

  if (profil === null) {
    return (
      <Anmeldung
        fertig={async (neu) => {
          await profilSpeichern(neu)
          setProfil(neu)
        }}
      />
    )
  }

  return (
    <main>
      <h1>🐭 Hallo {profil.anzeigename}!</h1>
      <p className="aufgabe">
        {aufgabe.a} + {aufgabe.b} = ?
      </p>
      <div className="antworten">
        {antworten.map((antwort) => (
          <button
            key={antwort}
            onClick={() => setRueckmeldung(istRichtig(aufgabe, antwort) ? 'Super! 🧀' : 'Versuch es noch mal!')}
          >
            {antwort}
          </button>
        ))}
      </div>
      <p className="rueckmeldung">{rueckmeldung}</p>
    </main>
  )
}

export default App

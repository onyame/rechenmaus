import { useState } from 'react'
import { istRichtig, type Aufgabe } from './kern/aufgaben'

const aufgabe: Aufgabe = { a: 3, b: 4, rechenart: 'plus' }
const antworten = [6, 7, 8]

function App() {
  const [rueckmeldung, setRueckmeldung] = useState('')

  return (
    <main>
      <h1>🐭 Rechenmaus</h1>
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

import { useEffect, useState } from 'react'
import { antwortmoeglichkeiten, aufgabenText, erzeugeGemischteAufgabe, istRichtig, type Rechenart, type Zahlenraum } from './kern/aufgaben'

const PAUSE_NACH_RICHTIG_MS = 1200

function neueRunde(rechenarten: Rechenart[], zahlenraum: Zahlenraum) {
  const aufgabe = erzeugeGemischteAufgabe(rechenarten, zahlenraum)
  return { aufgabe, antworten: antwortmoeglichkeiten(aufgabe, zahlenraum) }
}

export function Ueben({ rechenarten, zahlenraum, zurueck }: { rechenarten: Rechenart[]; zahlenraum: Zahlenraum; zurueck: () => void }) {
  const [runde, setRunde] = useState(() => neueRunde(rechenarten, zahlenraum))
  const [rueckmeldung, setRueckmeldung] = useState('')
  const [richtig, setRichtig] = useState(false)
  const [geloest, setGeloest] = useState(false)
  const [kaese, setKaese] = useState(0)

  useEffect(() => {
    if (!geloest) return
    const zeit = setTimeout(() => {
      setRunde(neueRunde(rechenarten, zahlenraum))
      setRueckmeldung('')
      setGeloest(false)
    }, PAUSE_NACH_RICHTIG_MS)
    return () => clearTimeout(zeit)
  }, [geloest, rechenarten, zahlenraum])

  function antworten(antwort: number) {
    if (geloest) return
    if (istRichtig(runde.aufgabe, antwort)) {
      setRueckmeldung('Super! 🧀')
      setRichtig(true)
      setKaese((k) => k + 1)
      setGeloest(true)
    } else {
      setRueckmeldung('Versuch es noch mal!')
      setRichtig(false)
    }
  }

  return (
    <main className="ueben">
      <div className="leiste">
        <button className="zurueck" onClick={zurueck} aria-label="Zurück zur Auswahl">
          ⬅️
        </button>
        <span className="pille" aria-label={`${kaese} Käse`}>
          🧀 {kaese}
        </span>
      </div>
      <p className="aufgabe">{aufgabenText(runde.aufgabe)}</p>
      <div className="antworten">
        {runde.antworten.map((antwort) => (
          <button key={antwort} className="antwort" onClick={() => antworten(antwort)}>
            {antwort}
          </button>
        ))}
      </div>
      <p className={richtig ? 'rueckmeldung richtig' : 'rueckmeldung falsch'} role="status">
        {rueckmeldung}
      </p>
    </main>
  )
}

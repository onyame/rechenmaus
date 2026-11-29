import { useEffect, useRef, useState } from 'react'
import { antwortmoeglichkeiten, aufgabenText, erzeugeGemischteAufgabe, type Antwortart, type Rechenart, type Zahlenraum } from './kern/aufgaben'
import { minutenText, zeitstempel } from './kern/markdown'
import type { Profil } from './kern/profil'
import { neuerTest, type Eintrag, type Testergebnis } from './kern/test'
import { Zahlenfeld } from './Zahlenfeld'

interface Props {
  profil: Profil
  rechenarten: Rechenart[]
  zahlenraum: Zahlenraum
  antwortart: Antwortart
  anzahl: number
  minuten: number
  fertig: (test: Testergebnis) => void
  abbrechen: () => void
}

export function Testlauf({ profil, rechenarten, zahlenraum, antwortart, anzahl, minuten, fertig, abbrechen }: Props) {
  const zeitSekunden = minuten * 60
  const [start] = useState(() => ({ ms: Date.now(), beginn: zeitstempel(new Date()) }))
  const [aufgaben] = useState(() =>
    Array.from({ length: anzahl }, () => {
      const aufgabe = erzeugeGemischteAufgabe(rechenarten, zahlenraum)
      return { aufgabe, antworten: antwortmoeglichkeiten(aufgabe, zahlenraum) }
    }),
  )
  const [eintraege, setEintraege] = useState<Eintrag[]>([])
  const [restSekunden, setRestSekunden] = useState(zeitSekunden)
  const [eingabe, setEingabe] = useState('')
  const aufgabeSeit = useRef(0)
  const beendet = useRef(false)
  const eintraegeRef = useRef(eintraege)

  function beenden(beantwortet: Eintrag[]) {
    if (beendet.current) return
    beendet.current = true
    const dauer = Math.min(zeitSekunden, Math.round((Date.now() - start.ms) / 1000))
    const offen = aufgaben.slice(beantwortet.length).map(({ aufgabe }) => ({ aufgabe }))
    fertig({
      ...neuerTest(profil, start.beginn, rechenarten, zahlenraum, antwortart, zeitSekunden),
      dauerSekunden: dauer,
      eintraege: [...beantwortet, ...offen],
    })
  }

  const nr = eintraege.length

  useEffect(() => {
    eintraegeRef.current = eintraege
    aufgabeSeit.current = Date.now()
  }, [eintraege])

  // Uhr: mehrmals pro Sekunde neu berechnen, bei 0 beenden
  useEffect(() => {
    const uhr = setInterval(() => {
      const rest = Math.max(0, zeitSekunden - Math.floor((Date.now() - start.ms) / 1000))
      setRestSekunden(rest)
      if (rest === 0) beenden(eintraegeRef.current)
    }, 250)
    return () => clearInterval(uhr)
  })

  if (nr >= anzahl) return null
  const aktuell = aufgaben[nr]

  function waehle(antwort: number) {
    const jetzt = Date.now()
    const neu = [...eintraege, { aufgabe: aktuell.aufgabe, antwort, sekunden: Math.round((jetzt - aufgabeSeit.current) / 1000) }]
    aufgabeSeit.current = jetzt
    setEintraege(neu)
    setEingabe('')
    if (neu.length === anzahl) beenden(neu)
  }

  return (
    <main className="ueben">
      <div className="leiste">
        <button className="zurueck" onClick={abbrechen} aria-label="Test abbrechen">
          ⬅️
        </button>
        <span className="pille">
          {nr + 1} / {anzahl}
        </span>
        <span className={restSekunden <= 10 ? 'pille uhr knapp' : 'pille uhr'} aria-label="verbleibende Zeit">
          ⏱️ {minutenText(restSekunden)}
        </span>
      </div>
      <p className="aufgabe">{aufgabenText(aktuell.aufgabe)}</p>
      {antwortart === 'eingabe' ? (
        <Zahlenfeld eingabe={eingabe} aendern={setEingabe} fertig={() => waehle(Number(eingabe))} zahlenraum={zahlenraum} />
      ) : (
        <div className="antworten">
          {aktuell.antworten.map((antwort) => (
            <button key={antwort} className="antwort" onClick={() => waehle(antwort)}>
              {antwort}
            </button>
          ))}
        </div>
      )}
    </main>
  )
}

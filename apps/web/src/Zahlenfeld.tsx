import { useEffect } from 'react'
import { zifferAnhaengen, type Zahlenraum } from './kern/aufgaben'

interface Props {
  eingabe: string
  aendern: (eingabe: string) => void
  fertig: () => void
  zahlenraum: Zahlenraum
}

/** Großes Zahlenfeld zum Eintippen des Ergebnisses. Am Computer geht auch die Tastatur. */
export function Zahlenfeld({ eingabe, aendern, fertig, zahlenraum }: Props) {
  useEffect(() => {
    function taste(e: KeyboardEvent) {
      if (/^[0-9]$/.test(e.key)) aendern(zifferAnhaengen(eingabe, Number(e.key), zahlenraum))
      else if (e.key === 'Backspace') aendern(eingabe.slice(0, -1))
      else if (e.key === 'Enter' && eingabe !== '') fertig()
    }
    window.addEventListener('keydown', taste)
    return () => window.removeEventListener('keydown', taste)
  }, [eingabe, aendern, fertig, zahlenraum])

  return (
    <div className="zahlenfeld">
      <output className="eingabe" aria-live="polite" aria-label="Deine Antwort">
        {eingabe || ' '}
      </output>
      <div className="tasten">
        {[1, 2, 3, 4, 5, 6, 7, 8, 9].map((z) => (
          <button key={z} className="taste" onClick={() => aendern(zifferAnhaengen(eingabe, z, zahlenraum))}>
            {z}
          </button>
        ))}
        <button className="taste loeschen" onClick={() => aendern(eingabe.slice(0, -1))} aria-label="Löschen">
          ⌫
        </button>
        <button className="taste" onClick={() => aendern(zifferAnhaengen(eingabe, 0, zahlenraum))}>
          0
        </button>
        <button className="taste ok" disabled={eingabe === ''} onClick={fertig} aria-label="Fertig">
          ✔
        </button>
      </div>
    </div>
  )
}

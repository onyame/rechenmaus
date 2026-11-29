import { ergebnis, rechenartenText, ZEICHEN } from './kern/aufgaben'
import { minutenText } from './kern/markdown'
import { ANTWORTART_TEXT, bewertung, BEWERTUNGSZEICHEN, zusammenfassen, type Testergebnis } from './kern/test'

export function Auswertung({ test, fertig }: { test: Testergebnis; fertig: () => void }) {
  const z = zusammenfassen(test)
  const zeitUm = z.offen > 0

  return (
    <main className="anmeldung">
      <h1>{zeitUm ? '⏰ Die Zeit ist um!' : '🎉 Geschafft!'}</h1>
      <p className="aufgabe">
        {z.richtig} von {z.aufgaben} richtig
      </p>
      <p className="kaesereihe">{'🧀'.repeat(z.richtig) || '🐭'}</p>
      <p className="zaehler">
        <span className="richtig">✅ {z.richtig} richtig</span>
        <span className="falsch">❌ {z.falsch} falsch</span>
        <span className="offen">⏰ {z.offen} offen</span>
      </p>
      <p className="nebentext">
        {rechenartenText(test.rechenarten)} bis {test.zahlenraum} · {ANTWORTART_TEXT[test.antwortart]} · ⏱️ {minutenText(test.dauerSekunden)} von {minutenText(test.zeitSekunden)} Minuten
      </p>

      <table className="liste karte">
        <thead>
          <tr>
            <th>Nr.</th>
            <th>Aufgabe</th>
            <th>Antwort</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {test.eintraege.map((e, i) => (
            <tr key={i}>
              <td>{i + 1}</td>
              <td className="rechnung">
                {e.aufgabe.a} {ZEICHEN[e.aufgabe.rechenart]} {e.aufgabe.b} = {ergebnis(e.aufgabe)}
              </td>
              <td>{e.antwort ?? '–'}</td>
              <td>{BEWERTUNGSZEICHEN[bewertung(e)]}</td>
            </tr>
          ))}
        </tbody>
      </table>

      <button className="los" onClick={fertig}>
        Fertig ✔️
      </button>
    </main>
  )
}

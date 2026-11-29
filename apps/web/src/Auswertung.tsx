import { ergebnis, NAME, ZEICHEN } from './kern/aufgaben'
import { minutenText } from './kern/markdown'
import { bewertung, BEWERTUNGSZEICHEN, zusammenfassen, type Testergebnis } from './kern/test'

export function Auswertung({ test, fertig }: { test: Testergebnis; fertig: () => void }) {
  const z = zusammenfassen(test)
  const zeitUm = z.offen > 0

  return (
    <main className="anmeldung">
      <h1>{zeitUm ? '⏰ Die Zeit ist um!' : '🎉 Geschafft!'}</h1>
      <p className="aufgabe">
        {z.richtig} von {z.aufgaben} richtig
      </p>
      <p className="frage">{'🧀'.repeat(z.richtig) || '🐭'}</p>
      <p>
        ✅ {z.richtig} richtig · ❌ {z.falsch} falsch · ⏰ {z.offen} offen
        <br />
        {NAME[test.rechenart]} bis {test.zahlenraum} · ⏱️ {minutenText(test.dauerSekunden)} von {minutenText(test.zeitSekunden)} Minuten
      </p>

      <table className="liste">
        <thead>
          <tr>
            <th>Nr.</th>
            <th>Aufgabe</th>
            <th>Deine Antwort</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {test.eintraege.map((e, i) => (
            <tr key={i}>
              <td>{i + 1}</td>
              <td>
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

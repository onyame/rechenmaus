import { useEffect, useState } from 'react'
import { rechenartenText } from './kern/aufgaben'
import { minutenText } from './kern/markdown'
import type { Profil } from './kern/profil'
import { testsLaden } from './kern/speicher'
import { datumText, type Zusammenfassung } from './kern/test'

export function Testuebersicht({ profil, zurueck }: { profil: Profil; zurueck: () => void }) {
  const [tests, setTests] = useState<Zusammenfassung[]>()

  useEffect(() => {
    testsLaden(profil.id).then(setTests)
  }, [profil.id])

  return (
    <main className="anmeldung">
      <div className="leiste">
        <button className="zurueck" onClick={zurueck} aria-label="Zurück zur Auswahl">
          ⬅️
        </button>
      </div>
      <h1>📊 Meine Tests</h1>
      {tests?.length === 0 && <p className="frage">Noch keine Tests. 🐭</p>}
      {tests && tests.length > 0 && (
        <table className="liste karte">
          <thead>
            <tr>
              <th>Wann</th>
              <th>Aufgaben</th>
              <th>Richtig</th>
              <th>Zeit</th>
            </tr>
          </thead>
          <tbody>
            {tests.map((t) => (
              <tr key={t.beginn}>
                <td>{datumText(t.beginn)}</td>
                <td>
                  {rechenartenText(t.rechenarten)} bis {t.zahlenraum}
                  {t.antwortart === 'eingabe' && ' 🔢'}
                </td>
                <td className="rechnung">
                  <strong>
                    {t.richtig} / {t.aufgaben}
                  </strong>
                </td>
                <td className="rechnung">⏱️ {minutenText(t.dauerSekunden)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </main>
  )
}

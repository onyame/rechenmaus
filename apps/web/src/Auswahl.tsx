import { useState } from 'react'
import { NAME, RECHENARTEN, ZAHLENRAEUME, ZEICHEN, zahlenraumFuer, type Rechenart, type Zahlenraum } from './kern/aufgaben'
import type { Profil } from './kern/profil'
import { ANZAHLEN, ZEITEN_MINUTEN } from './kern/test'

export type Modus = 'ueben' | 'test'

export interface Einstellung {
  modus: Modus
  rechenart: Rechenart
  zahlenraum: Zahlenraum
  anzahl: number
  minuten: number
}

function Wahl<T extends string | number>({
  werte,
  gewaehlt,
  waehle,
  oben,
  unten,
}: {
  werte: readonly T[]
  gewaehlt: T
  waehle: (wert: T) => void
  oben: (wert: T) => string
  unten: (wert: T) => string
}) {
  return (
    <div className="antworten">
      {werte.map((w) => (
        <button key={w} className={w === gewaehlt ? 'wahl gewaehlt' : 'wahl'} aria-pressed={w === gewaehlt} onClick={() => waehle(w)}>
          {oben(w)}
          <span className="jahrgang">{unten(w)}</span>
        </button>
      ))}
    </div>
  )
}

export function Auswahl({ profil, los, meineTests }: { profil: Profil; los: (einstellung: Einstellung) => void; meineTests: () => void }) {
  const [modus, setModus] = useState<Modus>('ueben')
  const [rechenart, setRechenart] = useState<Rechenart>('plus')
  const [zahlenraum, setZahlenraum] = useState<Zahlenraum>(zahlenraumFuer(profil.jahrgangsstufe))
  const [anzahl, setAnzahl] = useState(10)
  const [minuten, setMinuten] = useState(5)

  return (
    <main className="anmeldung">
      <header className="kopf">
        <img className="logo-klein" src="/kgs-logo-weiss-512.png" alt="Logo der KGS Mainzer Straße" />
        <h1>Hallo {profil.anzeigename}! 🐭</h1>
      </header>

      <Wahl<Modus>
        werte={['ueben', 'test']}
        gewaehlt={modus}
        waehle={setModus}
        oben={(m) => (m === 'ueben' ? '🏋️' : '📝')}
        unten={(m) => (m === 'ueben' ? 'Üben' : 'Test')}
      />

      <section className="karte">
      <p className="frage">🧮 Was möchtest du rechnen?</p>
      <Wahl werte={RECHENARTEN} gewaehlt={rechenart} waehle={setRechenart} oben={(r) => ZEICHEN[r]} unten={(r) => NAME[r]} />

      <p className="frage">🔢 Bis zu welcher Zahl?</p>
      <Wahl werte={ZAHLENRAEUME} gewaehlt={zahlenraum} waehle={setZahlenraum} oben={String} unten={() => 'bis'} />
      </section>

      {modus === 'test' && (
        <section className="karte">
          <p className="frage">📋 Wie viele Aufgaben?</p>
          <Wahl werte={ANZAHLEN} gewaehlt={anzahl} waehle={setAnzahl} oben={String} unten={() => 'Aufgaben'} />
          <p className="frage">⏱️ Wie viel Zeit?</p>
          <Wahl werte={ZEITEN_MINUTEN} gewaehlt={minuten} waehle={setMinuten} oben={String} unten={() => 'Minuten'} />
        </section>
      )}

      <button className="los" onClick={() => los({ modus, rechenart, zahlenraum, anzahl, minuten })}>
        Los geht's! ▶️
      </button>
      <button className="nebenknopf" onClick={meineTests}>
        📊 Meine Tests
      </button>
    </main>
  )
}

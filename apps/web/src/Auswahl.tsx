import { useState } from 'react'
import { ANTWORTARTEN, NAME, RECHENARTEN, sortiereRechenarten, ZAHLENRAEUME, ZEICHEN, zahlenraumFuer, type Antwortart, type Rechenart, type Zahlenraum } from './kern/aufgaben'
import type { Profil } from './kern/profil'
import { ANZAHLEN, ZEITEN_MINUTEN } from './kern/test'

export type Modus = 'ueben' | 'test'

export interface Einstellung {
  modus: Modus
  rechenarten: Rechenart[]
  zahlenraum: Zahlenraum
  antwortart: Antwortart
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
  gewaehlt: T | readonly T[]
  waehle: (wert: T) => void
  oben: (wert: T) => string
  unten: (wert: T) => string
}) {
  return (
    <div className="antworten">
      {werte.map((w) => {
        const an = Array.isArray(gewaehlt) ? gewaehlt.includes(w) : w === gewaehlt
        return (
          <button key={w} className={an ? 'wahl gewaehlt' : 'wahl'} aria-pressed={an} onClick={() => waehle(w)}>
            {oben(w)}
            <span className="jahrgang">{unten(w)}</span>
          </button>
        )
      })}
    </div>
  )
}

interface Props {
  profil: Profil
  /** zuletzt gewählte Einstellung; beim ersten Mal Vorauswahl nach Jahrgang */
  letzte?: Einstellung
  los: (einstellung: Einstellung) => void
  meineTests: () => void
}

export function Auswahl({ profil, letzte, los, meineTests }: Props) {
  const [modus, setModus] = useState<Modus>(letzte?.modus ?? 'ueben')
  const [rechenarten, setRechenarten] = useState<Rechenart[]>(letzte?.rechenarten ?? ['plus'])

  // Mehrfachauswahl: an- und abwählen, mindestens eine Rechenart bleibt gewählt
  function umschalten(r: Rechenart) {
    if (!rechenarten.includes(r)) setRechenarten(sortiereRechenarten([...rechenarten, r]))
    else if (rechenarten.length > 1) setRechenarten(rechenarten.filter((x) => x !== r))
  }
  const [zahlenraum, setZahlenraum] = useState<Zahlenraum>(letzte?.zahlenraum ?? zahlenraumFuer(profil.jahrgangsstufe))
  const [antwortart, setAntwortart] = useState<Antwortart>(letzte?.antwortart ?? 'auswahl')
  const [anzahl, setAnzahl] = useState(letzte?.anzahl ?? 10)
  const [minuten, setMinuten] = useState(letzte?.minuten ?? 5)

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
      <p className="hinweis">Du kannst mehrere wählen.</p>
      <Wahl werte={RECHENARTEN} gewaehlt={rechenarten} waehle={umschalten} oben={(r) => ZEICHEN[r]} unten={(r) => NAME[r]} />

      <p className="frage">🔢 Bis zu welcher Zahl?</p>
      <Wahl werte={ZAHLENRAEUME} gewaehlt={zahlenraum} waehle={setZahlenraum} oben={String} unten={() => 'bis'} />

      <p className="frage">✍️ Wie möchtest du antworten?</p>
      <Wahl
        werte={ANTWORTARTEN}
        gewaehlt={antwortart}
        waehle={setAntwortart}
        oben={(a) => (a === 'auswahl' ? '👆' : '🔢')}
        unten={(a) => (a === 'auswahl' ? 'Auswählen' : 'Eintippen')}
      />
      </section>

      {modus === 'test' && (
        <section className="karte">
          <p className="frage">📋 Wie viele Aufgaben?</p>
          <Wahl werte={ANZAHLEN} gewaehlt={anzahl} waehle={setAnzahl} oben={String} unten={() => 'Aufgaben'} />
          <p className="frage">⏱️ Wie viel Zeit?</p>
          <Wahl werte={ZEITEN_MINUTEN} gewaehlt={minuten} waehle={setMinuten} oben={String} unten={() => 'Minuten'} />
        </section>
      )}

      <button className="los" onClick={() => los({ modus, rechenarten, zahlenraum, antwortart, anzahl, minuten })}>
        Los geht's! ▶️
      </button>
      <button className="nebenknopf" onClick={meineTests}>
        📊 Meine Tests
      </button>
    </main>
  )
}

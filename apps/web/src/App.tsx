import { useEffect, useState } from 'react'
import { Anmeldung } from './Anmeldung'
import { Auswahl, type Einstellung } from './Auswahl'
import { Auswertung } from './Auswertung'
import type { Profil } from './kern/profil'
import { profilLaden, profilSpeichern, testSpeichern } from './kern/speicher'
import type { Testergebnis } from './kern/test'
import { Testlauf } from './Testlauf'
import { Testuebersicht } from './Testuebersicht'
import { Ueben } from './Ueben'

type Seite =
  | { art: 'auswahl' }
  | { art: 'laeuft'; einstellung: Einstellung }
  | { art: 'auswertung'; test: Testergebnis }
  | { art: 'meineTests' }

function App() {
  const [profil, setProfil] = useState<Profil | null>()
  const [seite, setSeite] = useState<Seite>({ art: 'auswahl' })
  const [letzte, setLetzte] = useState<Einstellung>()
  const zurAuswahl = () => setSeite({ art: 'auswahl' })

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

  switch (seite.art) {
    case 'auswahl':
      return (
        <Auswahl
          profil={profil}
          letzte={letzte}
          los={(einstellung) => {
            setLetzte(einstellung)
            setSeite({ art: 'laeuft', einstellung })
          }}
          meineTests={() => setSeite({ art: 'meineTests' })}
        />
      )
    case 'laeuft': {
      const e = seite.einstellung
      if (e.modus === 'ueben') return <Ueben rechenarten={e.rechenarten} zahlenraum={e.zahlenraum} antwortart={e.antwortart} zurueck={zurAuswahl} />
      return (
        <Testlauf
          profil={profil}
          rechenarten={e.rechenarten}
          zahlenraum={e.zahlenraum}
          antwortart={e.antwortart}
          anzahl={e.anzahl}
          minuten={e.minuten}
          abbrechen={zurAuswahl}
          fertig={async (test) => {
            await testSpeichern(test)
            setSeite({ art: 'auswertung', test })
          }}
        />
      )
    }
    case 'auswertung':
      return <Auswertung test={seite.test} fertig={zurAuswahl} />
    case 'meineTests':
      return <Testuebersicht profil={profil} zurueck={zurAuswahl} />
  }
}

export default App

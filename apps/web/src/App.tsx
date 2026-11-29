import { useEffect, useState } from 'react'
import { Anmeldung } from './Anmeldung'
import { Auswahl } from './Auswahl'
import type { Rechenart, Zahlenraum } from './kern/aufgaben'
import type { Profil } from './kern/profil'
import { profilLaden, profilSpeichern } from './kern/speicher'
import { Ueben } from './Ueben'

interface Uebung {
  rechenart: Rechenart
  zahlenraum: Zahlenraum
}

function App() {
  const [profil, setProfil] = useState<Profil | null>()
  const [uebung, setUebung] = useState<Uebung>()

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

  if (uebung) {
    return <Ueben {...uebung} zurueck={() => setUebung(undefined)} />
  }

  return <Auswahl profil={profil} los={(rechenart, zahlenraum) => setUebung({ rechenart, zahlenraum })} />
}

export default App

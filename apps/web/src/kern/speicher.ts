import { profilAlsMarkdown, profilAusMarkdown, type Profil } from './profil'
import { testAlsMarkdown, testDateiname, zusammenfassungAusMarkdown, type Testergebnis, type Zusammenfassung } from './test'

// Die Markdown-Dateien liegen im Origin Private File System (OPFS) des Browsers.
// Aufbau wie in docs/Datenspeicherung.md: Kinder/<id>/Profil.md und Kinder/<id>/Einheiten/<datei>.md

async function kinderOrdner(): Promise<FileSystemDirectoryHandle> {
  const wurzel = await navigator.storage.getDirectory()
  return wurzel.getDirectoryHandle('Kinder', { create: true })
}

async function einheitenOrdner(kindId: string): Promise<FileSystemDirectoryHandle> {
  const kind = await (await kinderOrdner()).getDirectoryHandle(kindId, { create: true })
  return kind.getDirectoryHandle('Einheiten', { create: true })
}

async function schreiben(ordner: FileSystemDirectoryHandle, name: string, inhalt: string): Promise<void> {
  const datei = await ordner.getFileHandle(name, { create: true })
  const schreiber = await datei.createWritable()
  await schreiber.write(inhalt)
  await schreiber.close()
}

export async function profilLaden(): Promise<Profil | undefined> {
  const kinder = await kinderOrdner()
  for await (const eintrag of kinder.values()) {
    if (eintrag.kind !== 'directory') continue
    try {
      const datei = await eintrag.getFileHandle('Profil.md')
      const profil = profilAusMarkdown(await (await datei.getFile()).text())
      if (profil) return profil
    } catch {
      // Ordner ohne Profil überspringen
    }
  }
  return undefined
}

export async function profilSpeichern(profil: Profil): Promise<void> {
  const ordner = await (await kinderOrdner()).getDirectoryHandle(profil.id, { create: true })
  await schreiben(ordner, 'Profil.md', profilAlsMarkdown(profil))
}

export async function testSpeichern(test: Testergebnis): Promise<void> {
  await schreiben(await einheitenOrdner(test.kindId), testDateiname(test), testAlsMarkdown(test))
}

/** Alle gespeicherten Tests eines Kindes, neueste zuerst. */
export async function testsLaden(kindId: string): Promise<Zusammenfassung[]> {
  const tests: Zusammenfassung[] = []
  for await (const eintrag of (await einheitenOrdner(kindId)).values()) {
    if (eintrag.kind !== 'file' || !eintrag.name.endsWith('.md')) continue
    const z = zusammenfassungAusMarkdown(await (await eintrag.getFile()).text())
    if (z) tests.push(z)
  }
  return tests.sort((x, y) => y.beginn.localeCompare(x.beginn))
}

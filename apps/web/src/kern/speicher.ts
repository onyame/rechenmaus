import { profilAlsMarkdown, profilAusMarkdown, type Profil } from './profil'

// Die Markdown-Dateien liegen im Origin Private File System (OPFS) des Browsers.
// Aufbau wie in docs/Datenspeicherung.md: Kinder/<id>/Profil.md

async function kinderOrdner(): Promise<FileSystemDirectoryHandle> {
  const wurzel = await navigator.storage.getDirectory()
  return wurzel.getDirectoryHandle('Kinder', { create: true })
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
  const datei = await ordner.getFileHandle('Profil.md', { create: true })
  const schreiber = await datei.createWritable()
  await schreiber.write(profilAlsMarkdown(profil))
  await schreiber.close()
}

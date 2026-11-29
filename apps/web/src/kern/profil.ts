export const JAHRGANGSSTUFEN = [1, 2, 3, 4] as const
export type Jahrgangsstufe = (typeof JAHRGANGSSTUFEN)[number]

export const MAX_NAMENSLAENGE = 20

export interface Profil {
  id: string
  anzeigename: string
  jahrgangsstufe: Jahrgangsstufe
  /** Datum im Format JJJJ-MM-TT */
  erstellt: string
}

/** Entfernt Leerzeichen am Rand und fasst mehrere Leerzeichen zusammen. */
export function bereinigeName(eingabe: string): string {
  return eingabe.trim().replace(/\s+/g, ' ')
}

/** Erzeugt eine ASCII-ID für Ordnernamen, z. B. „Özlem“ → „oezlem“. */
export function idAusName(name: string): string {
  const id = name
    .toLowerCase()
    .replace(/ä/g, 'ae')
    .replace(/ö/g, 'oe')
    .replace(/ü/g, 'ue')
    .replace(/ß/g, 'ss')
    .normalize('NFD')
    .replace(/\p{M}+/gu, '')
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '')
  return id === '' ? 'kind' : id
}

/** Bezeichnungen der Jahrgänge wie an der KGS Mainzer Straße. */
const JAHRGANGSNAMEN: Record<Jahrgangsstufe, string> = { 1: 'Ersti', 2: 'Zweiti', 3: 'Dritti', 4: 'Vierti' }

export function jahrgangsname(stufe: Jahrgangsstufe): string {
  return JAHRGANGSNAMEN[stufe]
}

export function erstelleProfil(eingabe: string, jahrgangsstufe: Jahrgangsstufe, erstellt: string): Profil {
  const anzeigename = bereinigeName(eingabe)
  return { id: idAusName(anzeigename), anzeigename, jahrgangsstufe, erstellt }
}

function yamlText(wert: string): string {
  return `"${wert.replace(/\\/g, '\\\\').replace(/"/g, '\\"')}"`
}

function yamlTextLesen(wert: string): string {
  if (!wert.startsWith('"')) return wert
  return wert.slice(1, -1).replace(/\\(["\\])/g, '$1')
}

export function profilAlsMarkdown(profil: Profil): string {
  const jahrgang = jahrgangsname(profil.jahrgangsstufe)
  const zeilen = [
    '---',
    'typ: kind',
    'format_version: 1',
    `id: ${profil.id}`,
    `anzeigename: ${yamlText(profil.anzeigename)}`,
    `jahrgangsstufe: ${profil.jahrgangsstufe}`,
    `jahrgangsname: ${yamlText(jahrgang)}`,
    `erstellt: ${profil.erstellt}`,
    'tags:',
    '  - rechenmaus/kind',
    '---',
    '',
    `# 🐭 ${profil.anzeigename}`,
    '',
    `${profil.anzeigename} gehört zu den ${jahrgang}s (${profil.jahrgangsstufe}. Klasse).`,
  ]
  return zeilen.join('\n') + '\n'
}

/** Liest ein Profil aus der Frontmatter. Gibt `undefined` zurück, wenn Angaben fehlen. */
export function profilAusMarkdown(markdown: string): Profil | undefined {
  const teile = markdown.split('\n')
  if (teile[0] !== '---') return undefined
  const ende = teile.indexOf('---', 1)
  if (ende < 0) return undefined

  const werte = new Map<string, string>()
  for (const zeile of teile.slice(1, ende)) {
    const treffer = /^([a-z_]+): (.+)$/.exec(zeile)
    if (treffer) werte.set(treffer[1], yamlTextLesen(treffer[2]))
  }

  const stufe = Number(werte.get('jahrgangsstufe'))
  const id = werte.get('id')
  const anzeigename = werte.get('anzeigename')
  const erstellt = werte.get('erstellt')
  if (werte.get('typ') !== 'kind' || !id || !anzeigename || !erstellt) return undefined
  if (!JAHRGANGSSTUFEN.includes(stufe as Jahrgangsstufe)) return undefined
  return { id, anzeigename, jahrgangsstufe: stufe as Jahrgangsstufe, erstellt }
}

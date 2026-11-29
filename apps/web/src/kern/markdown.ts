/** Text für YAML in Anführungszeichen, z. B. `Jo "Jojo"` → `"Jo \"Jojo\""`. */
export function yamlText(wert: string): string {
  return `"${wert.replace(/\\/g, '\\\\').replace(/"/g, '\\"')}"`
}

function yamlTextLesen(wert: string): string {
  if (!wert.startsWith('"')) return wert
  return wert.slice(1, -1).replace(/\\(["\\])/g, '$1')
}

/** Liest die einfachen `schluessel: wert`-Zeilen der Frontmatter. */
export function frontmatter(markdown: string): Map<string, string> | undefined {
  const teile = markdown.split('\n')
  if (teile[0] !== '---') return undefined
  const ende = teile.indexOf('---', 1)
  if (ende < 0) return undefined

  const werte = new Map<string, string>()
  for (const zeile of teile.slice(1, ende)) {
    const treffer = /^([a-z_]+): (.+)$/.exec(zeile)
    if (treffer) werte.set(treffer[1], yamlTextLesen(treffer[2]))
  }
  return werte
}

/** Zeitpunkt mit Zeitzone, z. B. `2026-11-29T10:15:30+01:00`. */
export function zeitstempel(datum: Date): string {
  const zwei = (z: number) => String(z).padStart(2, '0')
  const versatz = -datum.getTimezoneOffset()
  const vorzeichen = versatz >= 0 ? '+' : '-'
  return (
    `${datum.getFullYear()}-${zwei(datum.getMonth() + 1)}-${zwei(datum.getDate())}` +
    `T${zwei(datum.getHours())}:${zwei(datum.getMinutes())}:${zwei(datum.getSeconds())}` +
    `${vorzeichen}${zwei(Math.floor(Math.abs(versatz) / 60))}:${zwei(Math.abs(versatz) % 60)}`
  )
}

/** Sekunden als Minuten, z. B. 245 → `4:05`. */
export function minutenText(sekunden: number): string {
  return `${Math.floor(sekunden / 60)}:${String(sekunden % 60).padStart(2, '0')}`
}

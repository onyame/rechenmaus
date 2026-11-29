package de.rechenmaus.kern

import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/** Text für YAML in Anführungszeichen, z. B. `Jo "Jojo"` → `"Jo \"Jojo\""`. */
fun yamlText(wert: String): String =
    "\"" + wert.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

private fun yamlTextLesen(wert: String): String =
    if (wert.startsWith("\"")) wert.substring(1, wert.length - 1).replace(Regex("\\\\([\"\\\\])"), "$1") else wert

/** Liest die einfachen `schluessel: wert`-Zeilen der Frontmatter. */
fun frontmatter(markdown: String): Map<String, String>? {
    val teile = markdown.split("\n")
    if (teile.firstOrNull() != "---") return null
    val ende = teile.drop(1).indexOf("---").takeIf { it >= 0 }?.plus(1) ?: return null
    return teile.subList(1, ende).mapNotNull { zeile ->
        Regex("^([a-z_]+): (.+)$").find(zeile)?.destructured?.let { (k, v) -> k to yamlTextLesen(v) }
    }.toMap()
}

/** Zeitpunkt mit Zeitzone, z. B. `2026-11-29T10:15:30+01:00`. */
fun zeitstempel(zeit: OffsetDateTime = OffsetDateTime.now()): String =
    zeit.truncatedTo(ChronoUnit.SECONDS).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssxxx"))

/** Sekunden als Minuten, z. B. 245 → `4:05`. */
fun minutenText(sekunden: Int): String = "%d:%02d".format(sekunden / 60, sekunden % 60)

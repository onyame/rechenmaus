package de.rechenmaus.kern

import java.text.Normalizer

const val MAX_NAMENSLAENGE = 20
val JAHRGANGSSTUFEN = 1..4

data class Profil(
    val id: String,
    val anzeigename: String,
    val jahrgangsstufe: Int,
    /** Datum im Format JJJJ-MM-TT */
    val erstellt: String,
) {
    val jahrgangsname: String
        get() = jahrgangsname(jahrgangsstufe)

    fun alsMarkdown(): String {
        val zeilen = buildList {
            add("---")
            add("typ: kind")
            add("format_version: 1")
            add("id: $id")
            add("anzeigename: ${yamlText(anzeigename)}")
            add("jahrgangsstufe: $jahrgangsstufe")
            add("jahrgangsname: ${yamlText(jahrgangsname)}")
            add("erstellt: $erstellt")
            add("tags:")
            add("  - rechenmaus/kind")
            add("---")
            add("")
            add("# 🐭 $anzeigename")
            add("")
            add("$anzeigename gehört zu den ${jahrgangsname}s ($jahrgangsstufe. Klasse).")
        }
        return zeilen.joinToString("\n") + "\n"
    }

    companion object {
        fun erstellen(eingabe: String, jahrgangsstufe: Int, erstellt: String): Profil {
            val anzeigename = bereinigeName(eingabe)
            return Profil(idAusName(anzeigename), anzeigename, jahrgangsstufe, erstellt)
        }

        /** Liest ein Profil aus der Frontmatter. Gibt `null` zurück, wenn Angaben fehlen. */
        fun ausMarkdown(markdown: String): Profil? {
            val teile = markdown.split("\n")
            if (teile.firstOrNull() != "---") return null
            val ende = teile.drop(1).indexOf("---").takeIf { it >= 0 }?.plus(1) ?: return null

            val werte = teile.subList(1, ende).mapNotNull { zeile ->
                Regex("^([a-z_]+): (.+)$").find(zeile)?.destructured?.let { (k, v) -> k to yamlTextLesen(v) }
            }.toMap()

            if (werte["typ"] != "kind") return null
            val stufe = werte["jahrgangsstufe"]?.toIntOrNull()?.takeIf { it in JAHRGANGSSTUFEN } ?: return null
            return Profil(
                id = werte["id"] ?: return null,
                anzeigename = werte["anzeigename"] ?: return null,
                jahrgangsstufe = stufe,
                erstellt = werte["erstellt"] ?: return null,
            )
        }
    }
}

/** Entfernt Leerzeichen am Rand und fasst mehrere Leerzeichen zusammen. */
fun bereinigeName(eingabe: String): String = eingabe.trim().replace(Regex("\\s+"), " ")

/** Erzeugt eine ASCII-ID für Ordnernamen, z. B. „Özlem“ → „oezlem“. */
fun idAusName(name: String): String {
    val umschrieben = name.lowercase()
        .replace("ä", "ae")
        .replace("ö", "oe")
        .replace("ü", "ue")
        .replace("ß", "ss")
    val id = Normalizer.normalize(umschrieben, Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
        .replace(Regex("[^a-z0-9]+"), "-")
        .trim('-')
    return id.ifEmpty { "kind" }
}

/** Bezeichnungen der Jahrgänge wie an der KGS Mainzer Straße. */
fun jahrgangsname(stufe: Int): String = when (stufe) {
    1 -> "Ersti"
    2 -> "Zweiti"
    3 -> "Dritti"
    4 -> "Vierti"
    else -> throw IllegalArgumentException("Jahrgangsstufe $stufe gibt es nicht")
}

private fun yamlText(wert: String): String =
    "\"" + wert.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

private fun yamlTextLesen(wert: String): String =
    if (wert.startsWith("\"")) wert.substring(1, wert.length - 1).replace(Regex("\\\\([\"\\\\])"), "$1") else wert

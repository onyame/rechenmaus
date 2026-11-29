package de.rechenmaus.kern

val ANZAHLEN = listOf(5, 10, 20, 30)
val ZEITEN_MINUTEN = listOf(1, 2, 5, 10)

enum class Bewertung(val zeichen: String) { RICHTIG("✅"), FALSCH("❌"), OFFEN("⏰") }

data class Eintrag(
    val aufgabe: Aufgabe,
    /** `null`, wenn die Zeit vorher abgelaufen ist */
    val antwort: Int? = null,
    val sekunden: Int? = null,
) {
    val bewertung: Bewertung
        get() = when {
            antwort == null -> Bewertung.OFFEN
            aufgabe.istRichtig(antwort) -> Bewertung.RICHTIG
            else -> Bewertung.FALSCH
        }
}

data class Zusammenfassung(
    val beginn: String,
    val rechenarten: List<Rechenart>,
    val zahlenraum: Int,
    val antwortart: Antwortart,
    val aufgaben: Int,
    val richtig: Int,
    val falsch: Int,
    val offen: Int,
    val zeitSekunden: Int,
    val dauerSekunden: Int,
) {
    companion object {
        /** Liest die Zusammenfassung aus der Frontmatter. `null`, wenn die Datei kein Test ist. */
        fun ausMarkdown(markdown: String): Zusammenfassung? {
            val w = frontmatter(markdown) ?: return null
            if (w["typ"] != "test") return null
            fun zahl(k: String) = w[k]?.toIntOrNull()
            // Format 2: `rechenarten: [plus, minus]`, Format 1: `rechenart: plus`
            val ids = w["rechenarten"]?.removePrefix("[")?.removeSuffix("]")?.split(",")?.map { it.trim() }
                ?: listOfNotNull(w["rechenart"])
            val arten = ids.map { id -> Rechenart.entries.firstOrNull { it.id == id } ?: return null }
            if (arten.isEmpty()) return null
            val zahlenraum = zahl("zahlenraum")?.takeIf { it in ZAHLENRAEUME } ?: return null
            return Zusammenfassung(
                beginn = w["beginn"] ?: return null,
                rechenarten = sortiereRechenarten(arten),
                zahlenraum = zahlenraum,
                // ältere Dateien ohne Antwortart: aus drei Antworten ausgewählt
                antwortart = Antwortart.entries.firstOrNull { it.id == (w["antwortart"] ?: "auswahl") } ?: return null,
                aufgaben = zahl("aufgaben") ?: return null,
                richtig = zahl("richtig") ?: return null,
                falsch = zahl("falsch") ?: return null,
                offen = zahl("offen") ?: return null,
                zeitSekunden = zahl("zeit_sekunden") ?: return null,
                dauerSekunden = zahl("dauer_sekunden") ?: return null,
            )
        }
    }
}

/** z. B. `29.11.2026 um 10:15` */
fun datumText(beginn: String): String =
    "${beginn.substring(8, 10)}.${beginn.substring(5, 7)}.${beginn.substring(0, 4)} um ${beginn.substring(11, 16)}"

data class Testergebnis(
    val kindId: String,
    val anzeigename: String,
    /** Zeitpunkt mit Zeitzone, z. B. `2026-11-29T10:15:30+01:00` */
    val beginn: String,
    /** gewählte Rechenarten; jede Aufgabe hat ihre eigene */
    val rechenarten: List<Rechenart>,
    val zahlenraum: Int,
    val antwortart: Antwortart,
    val zeitSekunden: Int,
    val dauerSekunden: Int,
    val plattform: String,
    val eintraege: List<Eintrag>,
) {
    val zusammenfassung: Zusammenfassung
        get() {
            fun zaehle(b: Bewertung) = eintraege.count { it.bewertung == b }
            return Zusammenfassung(
                beginn, sortiereRechenarten(rechenarten), zahlenraum, antwortart, eintraege.size,
                zaehle(Bewertung.RICHTIG), zaehle(Bewertung.FALSCH), zaehle(Bewertung.OFFEN),
                zeitSekunden, dauerSekunden,
            )
        }

    /** z. B. `2026-11-29-101530-android.md` */
    val dateiname: String
        get() = beginn.substring(0, 10) + "-" + beginn.substring(11, 13) + beginn.substring(14, 16) +
            beginn.substring(17, 19) + "-" + plattform + ".md"

    fun alsMarkdown(): String {
        val z = zusammenfassung
        val link = "[[Kinder/$kindId/Profil|$anzeigename]]"
        val zeilen = listOf(
            "---",
            "typ: test",
            "format_version: 2",
            "kind: ${yamlText(link)}",
            "beginn: $beginn",
            "rechenarten: [${z.rechenarten.joinToString(", ") { it.id }}]",
            "zahlenraum: $zahlenraum",
            "antwortart: ${antwortart.id}",
            "aufgaben: ${z.aufgaben}",
            "richtig: ${z.richtig}",
            "falsch: ${z.falsch}",
            "offen: ${z.offen}",
            "zeit_sekunden: $zeitSekunden",
            "dauer_sekunden: $dauerSekunden",
            "plattform: $plattform",
            "tags:",
            "  - rechenmaus/test",
            "---",
            "",
            "# 📝 Test am ${datumText(beginn)}",
            "",
            "$link hat ${z.richtig} von ${z.aufgaben} Aufgaben richtig gelöst.",
            "",
            "- **Aufgaben:** ${rechenartenText(z.rechenarten)} bis $zahlenraum",
            "- **Antworten:** ${antwortart.text}",
            "- **Zeit:** ${minutenText(dauerSekunden)} von ${minutenText(zeitSekunden)} Minuten",
            "",
            "| Nr. | Aufgabe | Antwort | Bewertung | Zeit (s) |",
            "|---|---|---|---|---|",
        ) + eintraege.mapIndexed { i, e ->
            val a = e.aufgabe
            "| ${i + 1} | ${a.a} ${a.rechenart.zeichen} ${a.b} = ${a.ergebnis} | ${e.antwort ?: "–"} | " +
                "${e.bewertung.zeichen} | ${e.sekunden ?: "–"} |"
        }
        return zeilen.joinToString("\n") + "\n"
    }

    companion object {
        const val PLATTFORM = "android"
    }
}

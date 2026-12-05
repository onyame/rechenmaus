package de.rechenmaus.kern

/**
 * Kompakte Textform für Zustände, die Android beim Beenden der App im Hintergrund aufbewahrt
 * (rememberSaveable). Nur einfache Texte, damit nichts Parcelable sein muss.
 */
object Zustand {
    fun aufgabe(a: Aufgabe): String = "${a.a},${a.b},${a.rechenart.id}"

    fun aufgabe(text: String): Aufgabe {
        val (a, b, art) = text.split(",")
        return Aufgabe(a.toInt(), b.toInt(), Rechenart.ausId(art))
    }

    /** Aufgabe mit ihren Antwortmöglichkeiten, z. B. `3,4,plus|6,7,8`. */
    fun runde(runde: Pair<Aufgabe, List<Int>>): String = aufgabe(runde.first) + "|" + runde.second.joinToString(",")

    fun runde(text: String): Pair<Aufgabe, List<Int>> {
        val (aufgabe, antworten) = text.split("|")
        return aufgabe(aufgabe) to antworten.split(",").filter { it.isNotEmpty() }.map { it.toInt() }
    }

    /** Beantworteter Eintrag, z. B. `3,4,plus|7|4`; leere Felder für offen. */
    fun eintrag(e: Eintrag): String = aufgabe(e.aufgabe) + "|" + (e.antwort ?: "") + "|" + (e.sekunden ?: "")

    fun eintrag(text: String): Eintrag {
        val (aufgabe, antwort, sekunden) = text.split("|")
        return Eintrag(aufgabe(aufgabe), antwort.toIntOrNull(), sekunden.toIntOrNull())
    }
}

package de.rechenmaus.kern

import java.io.File

/**
 * Speichert die Daten als Markdown-Dateien, Aufbau wie in docs/Datenspeicherung.md:
 * Kinder/<id>/Profil.md und Kinder/<id>/Einheiten/<datei>.md
 */
class Speicher(private val wurzel: File) {
    private val kinder get() = File(wurzel, "Kinder")

    private fun einheiten(kindId: String) = File(File(kinder, kindId), "Einheiten")

    fun profilLaden(): Profil? =
        kinder.listFiles()
            ?.filter { it.isDirectory }
            ?.sortedBy { it.name }
            ?.firstNotNullOfOrNull { ordner ->
                File(ordner, "Profil.md").takeIf { it.isFile }?.let { Profil.ausMarkdown(it.readText()) }
            }

    fun profilSpeichern(profil: Profil) {
        val ordner = File(kinder, profil.id).apply { mkdirs() }
        File(ordner, "Profil.md").writeText(profil.alsMarkdown())
    }

    fun testSpeichern(test: Testergebnis) {
        val ordner = einheiten(test.kindId).apply { mkdirs() }
        File(ordner, test.dateiname).writeText(test.alsMarkdown())
    }

    /** Alle gespeicherten Tests eines Kindes, neueste zuerst. */
    fun testsLaden(kindId: String): List<Zusammenfassung> =
        einheiten(kindId).listFiles { datei -> datei.isFile && datei.name.endsWith(".md") }
            .orEmpty()
            .mapNotNull { Zusammenfassung.ausMarkdown(it.readText()) }
            .sortedByDescending { it.beginn }
}

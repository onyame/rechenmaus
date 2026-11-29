package de.rechenmaus.kern

import java.io.File

/**
 * Speichert die Daten als Markdown-Dateien, Aufbau wie in docs/Datenspeicherung.md:
 * Kinder/<id>/Profil.md
 */
class Speicher(private val wurzel: File) {
    private val kinder get() = File(wurzel, "Kinder")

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
}

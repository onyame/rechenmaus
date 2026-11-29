package de.rechenmaus.kern

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import java.nio.file.Files

class ProfilTest {
    private val testfaelle = Json.parseToJsonElement(
        File("../../../shared/inhalte/testfaelle/profil.json").readText()
    ).jsonObject

    @Test
    fun gemeinsameTestfaelle() {
        val erstellt = testfaelle["erstellt"]!!.jsonPrimitive.content
        val faelle = testfaelle["faelle"]!!.jsonArray
        check(faelle.isNotEmpty())
        for (fall in faelle.map { it.jsonObject }) {
            val eingabe = fall["eingabe"]!!.jsonPrimitive.content
            val profil = Profil.erstellen(eingabe, fall["jahrgangsstufe"]!!.jsonPrimitive.int, erstellt)
            assertEquals(eingabe, fall["anzeigename"]!!.jsonPrimitive.content, profil.anzeigename)
            assertEquals(eingabe, fall["id"]!!.jsonPrimitive.content, profil.id)
            assertEquals(eingabe, fall["jahrgangsname"]!!.jsonPrimitive.content, profil.jahrgangsname)
            assertEquals(eingabe, fall["markdown"]!!.jsonPrimitive.content, profil.alsMarkdown())
            assertEquals(eingabe, profil, Profil.ausMarkdown(fall["markdown"]!!.jsonPrimitive.content))
        }
    }

    @Test
    fun lehntDateienOhneProfilAb() {
        assertNull(Profil.ausMarkdown("# Notiz\n"))
    }

    @Test
    fun speichertUndLaedtProfil() {
        val ordner = Files.createTempDirectory("rechenmaus").toFile()
        val speicher = Speicher(ordner)
        assertNull(speicher.profilLaden())

        val profil = Profil.erstellen("Özlem", 1, "2026-11-29")
        speicher.profilSpeichern(profil)
        assertEquals(profil, speicher.profilLaden())
        assert(File(ordner, "Kinder/oezlem/Profil.md").isFile)
        ordner.deleteRecursively()
    }
}

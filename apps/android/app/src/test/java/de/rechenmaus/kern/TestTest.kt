package de.rechenmaus.kern

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.time.OffsetDateTime
import java.time.ZoneOffset

class TestTest {
    private val testfaelle = Json.parseToJsonElement(
        File("../../../shared/inhalte/testfaelle/test.json").readText()
    ).jsonObject

    private fun JsonObject.text(k: String) = this[k]!!.jsonPrimitive.content
    private fun JsonObject.zahl(k: String) = this[k]!!.jsonPrimitive.int
    private fun JsonObject.zahlOderNull(k: String) = this[k]!!.takeUnless { it is JsonNull }?.jsonPrimitive?.int

    private fun ausEingabe(e: JsonObject): Testergebnis {
        return Testergebnis(
            kindId = e.text("kind_id"),
            anzeigename = e.text("anzeigename"),
            beginn = e.text("beginn"),
            rechenarten = e["rechenarten"]!!.jsonArray.map { Rechenart.ausId(it.jsonPrimitive.content) },
            zahlenraum = e.zahl("zahlenraum"),
            antwortart = Antwortart.entries.first { it.id == e.text("antwortart") },
            zeitSekunden = e.zahl("zeit_sekunden"),
            dauerSekunden = e.zahl("dauer_sekunden"),
            plattform = e.text("plattform"),
            eintraege = e["eintraege"]!!.jsonArray.map { it.jsonObject }.map {
                Eintrag(Aufgabe(it.zahl("a"), it.zahl("b"), Rechenart.ausId(it.text("rechenart"))), it.zahlOderNull("antwort"), it.zahlOderNull("sekunden"))
            },
        )
    }

    private fun erwartet(z: JsonObject) = Zusammenfassung(
        z.text("beginn"), z["rechenarten"]!!.jsonArray.map { Rechenart.ausId(it.jsonPrimitive.content) }, z.zahl("zahlenraum"),
        Antwortart.entries.first { it.id == z.text("antwortart") }, z.zahl("aufgaben"),
        z.zahl("richtig"), z.zahl("falsch"), z.zahl("offen"), z.zahl("zeit_sekunden"), z.zahl("dauer_sekunden"),
    )

    private val faelle get() = testfaelle["faelle"]!!.jsonArray.map { it.jsonObject }

    @Test
    fun bietetDieselbenAnzahlenUndZeitenAn() {
        assertEquals(testfaelle["anzahlen"]!!.jsonArray.map { it.jsonPrimitive.int }, ANZAHLEN)
        assertEquals(testfaelle["zeiten_minuten"]!!.jsonArray.map { it.jsonPrimitive.int }, ZEITEN_MINUTEN)
        assertEquals(testfaelle["antwortarten"]!!.jsonArray.map { it.jsonPrimitive.content }, Antwortart.entries.map { it.id })
    }

    @Test
    fun gemeinsameTestfaelle() {
        check(faelle.isNotEmpty())
        for (fall in faelle) {
            val test = ausEingabe(fall["eingabe"]!!.jsonObject)
            val z = erwartet(fall["zusammenfassung"]!!.jsonObject)
            assertEquals(fall.text("dateiname"), test.dateiname)
            assertEquals(fall.text("markdown"), test.alsMarkdown())
            assertEquals(z, test.zusammenfassung)
            assertEquals(z, Zusammenfassung.ausMarkdown(fall.text("markdown")))
        }
    }

    @Test
    fun liestDateienImAltenFormat1() {
        val alt = testfaelle["alt_v1"]!!.jsonObject
        assertEquals(erwartet(alt["zusammenfassung"]!!.jsonObject), Zusammenfassung.ausMarkdown(alt.text("markdown")))
    }

    @Test
    fun erkenntDateienDieKeinTestSind() {
        assertNull(Zusammenfassung.ausMarkdown(faelle[0].text("markdown").replace("typ: test", "typ: kind")))
    }

    @Test
    fun speichertUndLaedtTests() {
        val ordner = Files.createTempDirectory("rechenmaus").toFile()
        val speicher = Speicher(ordner)
        val tests = faelle.map { ausEingabe(it["eingabe"]!!.jsonObject).copy(kindId = "mia") }
        tests.forEach(speicher::testSpeichern)
        assertEquals(tests.map { it.zusammenfassung }.sortedByDescending { it.beginn }, speicher.testsLaden("mia"))
        assertTrue(speicher.testsLaden("niemand").isEmpty())
        ordner.deleteRecursively()
    }

    @Test
    fun schreibtZeitstempelUndMinuten() {
        assertEquals("2026-11-29T10:15:00+01:00", zeitstempel(OffsetDateTime.of(2026, 11, 29, 10, 15, 0, 5, ZoneOffset.ofHours(1))))
        assertEquals("2026-11-29T10:15:30+00:00", zeitstempel(OffsetDateTime.of(2026, 11, 29, 10, 15, 30, 0, ZoneOffset.UTC)))
        assertEquals("4:05", minutenText(245))
    }
}

package de.rechenmaus.kern

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AufgabenTest {
    private val testfaelle = Json.parseToJsonElement(
        File("../../../shared/inhalte/testfaelle/aufgaben.json").readText()
    ).jsonObject

    private fun liste(name: String) = testfaelle[name]!!.jsonArray.map { it.jsonObject }

    @Test
    fun bietetDieselbenRechenartenUndZahlenraeumeAn() {
        val erwartet = liste("rechenarten").map {
            listOf("id", "zeichen", "name", "fachbegriff").map { k -> it[k]!!.jsonPrimitive.content }
        }
        assertEquals(erwartet, Rechenart.entries.map { listOf(it.id, it.zeichen, it.bezeichnung, it.fachbegriff) })
        assertEquals(testfaelle["zahlenraeume"]!!.jsonArray.map { it.jsonPrimitive.int }, ZAHLENRAEUME)
    }

    @Test
    fun rechnetRichtig() {
        for (fall in liste("ergebnisse")) {
            val aufgabe = Aufgabe(
                fall["a"]!!.jsonPrimitive.int,
                fall["b"]!!.jsonPrimitive.int,
                Rechenart.ausId(fall["rechenart"]!!.jsonPrimitive.content),
            )
            val ergebnis = fall["ergebnis"]!!.jsonPrimitive.int
            assertEquals(ergebnis, aufgabe.ergebnis)
            assertEquals(fall["text"]!!.jsonPrimitive.content, aufgabe.text)
            assertTrue(aufgabe.istRichtig(ergebnis))
            assertTrue(!aufgabe.istRichtig(ergebnis + 1))
        }
    }

    @Test
    fun erkenntGueltigeAufgaben() {
        for (fall in liste("gueltigkeit")) {
            val aufgabe = Aufgabe(
                fall["a"]!!.jsonPrimitive.int,
                fall["b"]!!.jsonPrimitive.int,
                Rechenart.ausId(fall["rechenart"]!!.jsonPrimitive.content),
            )
            assertEquals(fall.toString(), fall["gueltig"]!!.jsonPrimitive.boolean, aufgabe.istGueltig(fall["zahlenraum"]!!.jsonPrimitive.int))
        }
    }

    @Test
    fun eingabeAufDemZahlenfeld() {
        assertEquals(2, maxStellen(10))
        assertEquals(4, maxStellen(1000))
        assertEquals("12", zifferAnhaengen("1", 2, 20))
        assertEquals("12", zifferAnhaengen("12", 3, 20))
        assertEquals("9999", zifferAnhaengen("999", 9, 1000))
        assertEquals("0", zifferAnhaengen("", 0, 10))
        assertEquals("7", zifferAnhaengen("0", 7, 10))
        assertEquals("0", zifferAnhaengen("0", 0, 10))
    }

    @Test
    fun mischtNurDieGewaehltenRechenarten() {
        assertEquals(listOf(Rechenart.PLUS, Rechenart.GETEILT), sortiereRechenarten(listOf(Rechenart.GETEILT, Rechenart.PLUS)))
        assertEquals("Plus", rechenartenText(listOf(Rechenart.PLUS)))
        assertEquals("Plus und Minus", rechenartenText(listOf(Rechenart.MINUS, Rechenart.PLUS)))
        assertEquals("Plus, Mal und Geteilt", rechenartenText(listOf(Rechenart.GETEILT, Rechenart.PLUS, Rechenart.MAL)))

        val gewaehlt = listOf(Rechenart.MINUS, Rechenart.MAL)
        val gesehen = List(500) { Aufgabe.erzeugenGemischt(gewaehlt, 100) }
        assertTrue(gesehen.all { it.rechenart in gewaehlt && it.istGueltig(100) })
        assertEquals(gewaehlt.toSet(), gesehen.map { it.rechenart }.toSet())
    }

    @Test
    fun zufaelligeAufgabenSindGueltig() {
        for (rechenart in Rechenart.entries) {
            for (n in ZAHLENRAEUME) {
                repeat(500) {
                    val aufgabe = Aufgabe.erzeugen(rechenart, n)
                    assertTrue("$aufgabe bis $n", aufgabe.istGueltig(n))

                    val antworten = aufgabe.antwortmoeglichkeiten(n)
                    assertEquals(3, antworten.size)
                    assertEquals(3, antworten.toSet().size)
                    assertTrue(aufgabe.ergebnis in antworten)
                    assertTrue(antworten.all { it in 0..n })
                }
            }
        }
    }
}

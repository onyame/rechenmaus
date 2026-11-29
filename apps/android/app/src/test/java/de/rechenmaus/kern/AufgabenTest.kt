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

package de.rechenmaus.kern

import org.junit.Assert.assertEquals
import org.junit.Test

class ZustandTest {
    @Test
    fun aufgabeUndRundeUeberstehenDasSpeichern() {
        for (rechenart in Rechenart.entries) {
            repeat(50) {
                val aufgabe = Aufgabe.erzeugen(rechenart, 1000)
                val runde = aufgabe to aufgabe.antwortmoeglichkeiten(1000)
                assertEquals(aufgabe, Zustand.aufgabe(Zustand.aufgabe(aufgabe)))
                assertEquals(runde, Zustand.runde(Zustand.runde(runde)))
            }
        }
    }

    @Test
    fun eintraegeUeberstehenDasSpeichern() {
        val aufgabe = Aufgabe(56, 8, Rechenart.GETEILT)
        for (e in listOf(Eintrag(aufgabe, 7, 4), Eintrag(aufgabe, 0, 0), Eintrag(aufgabe))) {
            assertEquals(e, Zustand.eintrag(Zustand.eintrag(e)))
        }
    }
}

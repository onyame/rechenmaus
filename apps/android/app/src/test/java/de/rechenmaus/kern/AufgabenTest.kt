package de.rechenmaus.kern

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AufgabenTest {
    @Test
    fun rechnetPlusUndMinus() {
        assertEquals(7, Aufgabe(3, 4, Rechenart.PLUS).ergebnis)
        assertEquals(4, Aufgabe(9, 5, Rechenart.MINUS).ergebnis)
    }

    @Test
    fun prueftDieAntwort() {
        assertTrue(Aufgabe(2, 2, Rechenart.PLUS).istRichtig(4))
        assertFalse(Aufgabe(2, 2, Rechenart.PLUS).istRichtig(5))
    }
}

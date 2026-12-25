package de.rechenmaus.kern

import org.junit.Assert.assertEquals
import org.junit.Test

class ErklaerungTest {
    @Test
    fun plusLegtZweiMengenZusammen() {
        assertEquals(Mengenbild.Zusammenlegen(3, 4), Aufgabe(3, 4, Rechenart.PLUS).mengenbild())
    }

    @Test
    fun minusNimmtWeg() {
        assertEquals(Mengenbild.Wegnehmen(9, 4), Aufgabe(9, 4, Rechenart.MINUS).mengenbild())
    }

    @Test
    fun malZeigtGruppenMitJeEinerAnzahl() {
        assertEquals(Mengenbild.Gruppen(anzahl = 3, je = 4), Aufgabe(3, 4, Rechenart.MAL).mengenbild())
    }

    @Test
    fun geteiltVerteiltAufDieGruppenMitDemErgebnisAlsGroesse() {
        // 12 Punkte auf 3 Gruppen: 3 Gruppen mit je 4 Punkten
        assertEquals(Mengenbild.Gruppen(anzahl = 3, je = 4), Aufgabe(12, 3, Rechenart.GETEILT).mengenbild())
    }
}

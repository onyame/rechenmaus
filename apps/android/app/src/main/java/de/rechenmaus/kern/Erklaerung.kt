package de.rechenmaus.kern

/**
 * Wie eine Aufgabe mit Punkten gezeigt wird. Die Anzeige zeigt Zahlen ab 10 als Zehner-Bündel
 * und die Einer als einzelne Punkte.
 */
sealed interface Mengenbild {
    /** Zwei Mengen werden zusammengelegt: a + b. */
    data class Zusammenlegen(val a: Int, val b: Int) : Mengenbild

    /** Von a Punkten werden b weggenommen. */
    data class Wegnehmen(val a: Int, val b: Int) : Mengenbild

    /** [anzahl] Gruppen mit je [je] Punkten. */
    data class Gruppen(val anzahl: Int, val je: Int) : Mengenbild
}

/** Das Mengenbild zu dieser Aufgabe, damit das Kind sieht, warum das Ergebnis stimmt. */
fun Aufgabe.mengenbild(): Mengenbild = when (rechenart) {
    Rechenart.PLUS -> Mengenbild.Zusammenlegen(a, b)
    Rechenart.MINUS -> Mengenbild.Wegnehmen(a, b)
    Rechenart.MAL -> Mengenbild.Gruppen(anzahl = a, je = b)
    Rechenart.GETEILT -> Mengenbild.Gruppen(anzahl = b, je = ergebnis)
}

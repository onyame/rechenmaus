package de.rechenmaus.kern

enum class Rechenart { PLUS, MINUS }

data class Aufgabe(val a: Int, val b: Int, val rechenart: Rechenart) {
    val ergebnis: Int
        get() = when (rechenart) {
            Rechenart.PLUS -> a + b
            Rechenart.MINUS -> a - b
        }

    fun istRichtig(antwort: Int): Boolean = antwort == ergebnis
}

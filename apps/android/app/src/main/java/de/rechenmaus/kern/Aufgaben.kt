package de.rechenmaus.kern

import kotlin.random.Random

enum class Rechenart(val id: String, val zeichen: String, val bezeichnung: String, val fachbegriff: String) {
    PLUS("plus", "+", "Plus", "Addition"),
    MINUS("minus", "−", "Minus", "Subtraktion"),
    MAL("mal", "·", "Mal", "Multiplikation"),
    GETEILT("geteilt", ":", "Geteilt", "Division");

    companion object {
        fun ausId(id: String): Rechenart = entries.first { it.id == id }
    }
}

val ZAHLENRAEUME = listOf(10, 20, 100, 1000)

/** Höchster Wert für einen Faktor bei Mal und für den Teiler bei Geteilt. */
private const val EINMALEINS = 10

data class Aufgabe(val a: Int, val b: Int, val rechenart: Rechenart) {
    val ergebnis: Int
        get() = when (rechenart) {
            Rechenart.PLUS -> a + b
            Rechenart.MINUS -> a - b
            Rechenart.MAL -> a * b
            Rechenart.GETEILT -> a / b
        }

    val text: String
        get() = "$a ${rechenart.zeichen} $b = ?"

    fun istRichtig(antwort: Int): Boolean = antwort == ergebnis

    fun istGueltig(n: Int): Boolean {
        if (a < 0 || b < 0) return false
        return when (rechenart) {
            Rechenart.PLUS -> a + b <= n
            Rechenart.MINUS -> b <= a && a <= n
            Rechenart.MAL -> a * b <= n && minOf(a, b) <= EINMALEINS
            Rechenart.GETEILT -> b in 1..EINMALEINS && a <= n && a % b == 0
        }
    }

    /** Drei verschiedene Antworten zwischen 0 und n, darunter das richtige Ergebnis. */
    fun antwortmoeglichkeiten(n: Int, zufall: Random = Random.Default): List<Int> {
        val richtig = ergebnis
        val abstaende = if (n >= 100) listOf(1, 2, 10) else listOf(1, 2)
        val falsch = abstaende.flatMap { listOf(richtig - it, richtig + it) }
            .filter { it in 0..n }
            .distinct()
            .shuffled(zufall)
            .take(2)
        return (falsch + richtig).shuffled(zufall)
    }

    companion object {
        /** Aufgabe mit einer zufällig gewählten Rechenart aus der Auswahl. */
        fun erzeugenGemischt(rechenarten: List<Rechenart>, n: Int, zufall: Random = Random.Default): Aufgabe =
            erzeugen(rechenarten.random(zufall), n, zufall)

        fun erzeugen(rechenart: Rechenart, n: Int, zufall: Random = Random.Default): Aufgabe = when (rechenart) {
            Rechenart.PLUS -> {
                val summe = zufall.nextInt(1, n + 1)
                val a = zufall.nextInt(0, summe + 1)
                Aufgabe(a, summe - a, rechenart)
            }
            Rechenart.MINUS -> {
                val a = zufall.nextInt(1, n + 1)
                Aufgabe(a, zufall.nextInt(0, a + 1), rechenart)
            }
            Rechenart.MAL -> {
                val klein = zufall.nextInt(1, minOf(EINMALEINS, n) + 1)
                val gross = zufall.nextInt(1, n / klein + 1)
                if (zufall.nextBoolean()) Aufgabe(klein, gross, rechenart) else Aufgabe(gross, klein, rechenart)
            }
            Rechenart.GETEILT -> {
                val b = zufall.nextInt(1, minOf(EINMALEINS, n) + 1)
                val q = zufall.nextInt(1, n / b + 1)
                Aufgabe(b * q, b, rechenart)
            }
        }
    }
}

/** Rechenarten ohne Doppelte in fester Reihenfolge: Plus, Minus, Mal, Geteilt. */
fun sortiereRechenarten(rechenarten: Collection<Rechenart>): List<Rechenart> =
    Rechenart.entries.filter { it in rechenarten }

/** z. B. „Plus“, „Plus und Minus“, „Plus, Minus und Mal“ */
fun rechenartenText(rechenarten: Collection<Rechenart>): String {
    val namen = sortiereRechenarten(rechenarten).map { it.bezeichnung }
    return if (namen.size == 1) namen[0] else namen.dropLast(1).joinToString(", ") + " und " + namen.last()
}

/** Wie das Kind antwortet: aus drei Antworten auswählen oder auf dem Zahlenfeld eintippen. */
enum class Antwortart(val id: String, val text: String) {
    AUSWAHL("auswahl", "aus drei ausgewählt"),
    EINGABE("eingabe", "eingetippt"),
}

/** Höchstzahl der Ziffern bei der Eingabe, z. B. 4 für den Zahlenraum bis 1000. */
fun maxStellen(n: Int): Int = n.toString().length

/** Hängt eine Ziffer an die Eingabe an: ohne führende Null und höchstens so lang wie der Zahlenraum. */
fun zifferAnhaengen(eingabe: String, ziffer: Int, n: Int): String {
    val neu = if (eingabe == "0") "$ziffer" else eingabe + ziffer
    return if (neu.length <= maxStellen(n)) neu else eingabe
}

/** Vorgewählter Zahlenraum je Jahrgang. */
fun zahlenraumFuer(stufe: Int): Int = when (stufe) {
    0 -> 10
    1 -> 20
    2 -> 100
    else -> 1000
}

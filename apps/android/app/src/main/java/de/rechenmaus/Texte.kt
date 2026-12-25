package de.rechenmaus

import net.andreas_schreiber.rechenmaus.R
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.rechenmaus.kern.Antwortart
import de.rechenmaus.kern.Aufgabe
import de.rechenmaus.kern.Rechenart
import de.rechenmaus.kern.sortiereRechenarten

/** Texte der Oberfläche aus `strings.xml` (die Kern-Texte bleiben für die gespeicherten Dateien). */

@Composable
fun Rechenart.anzeigename(): String = stringResource(
    when (this) {
        Rechenart.PLUS -> R.string.rechenart_plus
        Rechenart.MINUS -> R.string.rechenart_minus
        Rechenart.MAL -> R.string.rechenart_mal
        Rechenart.GETEILT -> R.string.rechenart_geteilt
    }
)

/** z. B. „Plus“, „Plus und Minus“, „Plus, Minus und Mal“ */
@Composable
fun rechenartenAnzeige(rechenarten: Collection<Rechenart>): String {
    val namen = sortiereRechenarten(rechenarten).map { it.anzeigename() }
    if (namen.size == 1) return namen[0]
    var vorne = namen[0]
    for (name in namen.subList(1, namen.size - 1)) vorne = stringResource(R.string.liste_komma, vorne, name)
    return stringResource(R.string.liste_und, vorne, namen.last())
}

@Composable
fun Antwortart.anzeige(): String = stringResource(
    when (this) {
        Antwortart.AUSWAHL -> R.string.antwortart_auswahl
        Antwortart.EINGABE -> R.string.antwortart_eingabe
    }
)

/** Aufgabe zum Vorlesen, z. B. „56 geteilt durch 8 gleich?“ */
@Composable
fun vorlesen(aufgabe: Aufgabe): String {
    val zeichen = stringResource(
        when (aufgabe.rechenart) {
            Rechenart.PLUS -> R.string.vorlesen_plus
            Rechenart.MINUS -> R.string.vorlesen_minus
            Rechenart.MAL -> R.string.vorlesen_mal
            Rechenart.GETEILT -> R.string.vorlesen_geteilt
        }
    )
    return stringResource(R.string.vorlesen_aufgabe, aufgabe.a, zeichen, aufgabe.b)
}

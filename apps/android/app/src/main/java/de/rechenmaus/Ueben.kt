package de.rechenmaus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.Antwortart
import de.rechenmaus.kern.Aufgabe
import de.rechenmaus.kern.Rechenart
import de.rechenmaus.kern.Zustand
import kotlinx.coroutines.delay

private const val PAUSE_NACH_RICHTIG_MS = 1200L

internal val RundenSpeicher = Saver<Pair<Aufgabe, List<Int>>, String>(save = { Zustand.runde(it) }, restore = { Zustand.runde(it) })

@Composable
fun Ueben(
    rechenarten: List<Rechenart>,
    zahlenraum: Int,
    antwortart: Antwortart,
    zurueck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // rememberSaveable: Die Übung übersteht, wenn Android die App im Hintergrund beendet
    var runde by rememberSaveable(stateSaver = RundenSpeicher) {
        mutableStateOf(Aufgabe.erzeugenGemischt(rechenarten, zahlenraum).let { it to it.antwortmoeglichkeiten(zahlenraum) })
    }
    val (aufgabe, antworten) = runde
    var rueckmeldung by rememberSaveable { mutableStateOf("") }
    var geloest by rememberSaveable { mutableStateOf(false) }
    var kaese by rememberSaveable { mutableIntStateOf(0) }
    var eingabe by rememberSaveable { mutableStateOf("") }

    fun antworten(antwort: Int) {
        if (geloest) return
        if (aufgabe.istRichtig(antwort)) {
            rueckmeldung = "Super! 🧀"
            kaese++
            geloest = true
        } else {
            rueckmeldung = "Versuch es noch mal!"
            eingabe = ""
        }
    }

    LaunchedEffect(geloest) {
        if (geloest) {
            delay(PAUSE_NACH_RICHTIG_MS)
            runde = Aufgabe.erzeugenGemischt(rechenarten, zahlenraum).let { it to it.antwortmoeglichkeiten(zahlenraum) }
            rueckmeldung = ""
            eingabe = ""
            geloest = false
        }
    }

    Aufgabenseite(
        modifier = modifier,
        kopfzeile = {
            Zurueckknopf("Zurück zur Auswahl", zurueck)
            Pille("🧀 $kaese", modifier = Modifier.semantics { contentDescription = "$kaese Käsestücke" })
        },
        aufgabe = { Aufgabentext(aufgabe.text) },
        antworten = { kompakt ->
            if (antwortart == Antwortart.EINGABE) {
                Zahlenfeld(eingabe, { eingabe = it }, { antworten(eingabe.toInt()) }, zahlenraum, kompakt)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    antworten.forEach { antwort -> Antwortknopf(antwort) { antworten(antwort) } }
                }
            }
        },
        unten = {
            Text(
                rueckmeldung,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (geloest) Farben.Richtig else Farben.Falsch,
                modifier = Modifier.heightIn(min = 36.dp).semantics { liveRegion = LiveRegionMode.Polite },
            )
        },
    )
}

/** Große lila Aufgabe, z. B. „3 + 4 = ?“. */
@Composable
fun Aufgabentext(text: String) {
    // passt sich der Breite an, z. B. „1000 − 999 = ?“ bei großer Systemschrift
    Box(Modifier.semantics { contentDescription = text.replace("= ?", "gleich?").replace("·", "mal").replace(":", "geteilt durch").replace("−", "minus") }) {
        PassenderText(text, 56.sp, Farben.Schullila, FontWeight.Black, kleinste = 24.sp)
    }
}

package de.rechenmaus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import kotlinx.coroutines.delay

private const val PAUSE_NACH_RICHTIG_MS = 1200L

@Composable
fun Ueben(
    rechenarten: List<Rechenart>,
    zahlenraum: Int,
    antwortart: Antwortart,
    zurueck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var aufgabe by remember { mutableStateOf(Aufgabe.erzeugenGemischt(rechenarten, zahlenraum)) }
    val antworten = remember(aufgabe) { aufgabe.antwortmoeglichkeiten(zahlenraum) }
    var rueckmeldung by remember { mutableStateOf("") }
    var geloest by remember { mutableStateOf(false) }
    var kaese by remember { mutableIntStateOf(0) }
    var eingabe by remember { mutableStateOf("") }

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
            aufgabe = Aufgabe.erzeugenGemischt(rechenarten, zahlenraum)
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
    Text(text, fontSize = 56.sp, fontWeight = FontWeight.Black, color = Farben.Schullila, maxLines = 1)
}

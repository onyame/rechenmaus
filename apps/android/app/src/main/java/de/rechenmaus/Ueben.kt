package de.rechenmaus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

    Column(modifier = modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Zurueckknopf("Zurück zur Auswahl", zurueck)
            Pille("🧀 $kaese")
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(if (antwortart == Antwortart.EINGABE) 14.dp else 24.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Aufgabentext(aufgabe.text)
            if (antwortart == Antwortart.EINGABE) {
                Zahlenfeld(eingabe, { eingabe = it }, { antworten(eingabe.toInt()) }, zahlenraum)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    antworten.forEach { antwort -> Antwortknopf(antwort) { antworten(antwort) } }
                }
            }
            Text(
                rueckmeldung,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (geloest) Farben.Richtig else Farben.Falsch,
                modifier = Modifier.heightIn(min = 36.dp),
            )
        }
    }
}

/** Große lila Aufgabe, z. B. „3 + 4 = ?“. */
@Composable
fun Aufgabentext(text: String) {
    Text(text, fontSize = 56.sp, fontWeight = FontWeight.Black, color = Farben.Schullila, maxLines = 1)
}

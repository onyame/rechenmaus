package de.rechenmaus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import de.rechenmaus.kern.Aufgabe
import de.rechenmaus.kern.Rechenart
import kotlinx.coroutines.delay

private const val PAUSE_NACH_RICHTIG_MS = 1200L

@Composable
fun Ueben(rechenart: Rechenart, zahlenraum: Int, zurueck: () -> Unit, modifier: Modifier = Modifier) {
    var aufgabe by remember { mutableStateOf(Aufgabe.erzeugen(rechenart, zahlenraum)) }
    val antworten = remember(aufgabe) { aufgabe.antwortmoeglichkeiten(zahlenraum) }
    var rueckmeldung by remember { mutableStateOf("") }
    var geloest by remember { mutableStateOf(false) }
    var kaese by remember { mutableIntStateOf(0) }

    LaunchedEffect(geloest) {
        if (geloest) {
            delay(PAUSE_NACH_RICHTIG_MS)
            aufgabe = Aufgabe.erzeugen(rechenart, zahlenraum)
            rueckmeldung = ""
            geloest = false
        }
    }

    Column(modifier = modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = zurueck) { Text("⬅️", fontSize = 32.sp) }
            Text("🧀 $kaese", fontSize = 28.sp)
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(aufgabe.text, fontSize = 52.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                antworten.forEach { antwort ->
                    Button(
                        onClick = {
                            if (geloest) return@Button
                            if (aufgabe.istRichtig(antwort)) {
                                rueckmeldung = "Super! 🧀"
                                kaese++
                                geloest = true
                            } else {
                                rueckmeldung = "Versuch es noch mal!"
                            }
                        },
                        modifier = Modifier.size(width = 100.dp, height = 80.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Kaese),
                    ) {
                        Text("$antwort", fontSize = if (antwort >= 1000) 22.sp else 28.sp, maxLines = 1)
                    }
                }
            }
            Text(rueckmeldung, fontSize = 22.sp)
        }
    }
}

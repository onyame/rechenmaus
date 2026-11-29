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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.Aufgabe
import de.rechenmaus.kern.Eintrag
import de.rechenmaus.kern.Profil
import de.rechenmaus.kern.Rechenart
import de.rechenmaus.kern.Testergebnis
import de.rechenmaus.kern.minutenText
import de.rechenmaus.kern.zeitstempel
import kotlinx.coroutines.delay

@Composable
fun Testlauf(
    profil: Profil,
    rechenart: Rechenart,
    zahlenraum: Int,
    anzahl: Int,
    minuten: Int,
    fertig: (Testergebnis) -> Unit,
    abbrechen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zeitSekunden = minuten * 60
    val startMs = remember { System.currentTimeMillis() }
    val beginn = remember { zeitstempel() }
    val aufgaben = remember {
        List(anzahl) { Aufgabe.erzeugen(rechenart, zahlenraum).let { it to it.antwortmoeglichkeiten(zahlenraum) } }
    }
    val eintraege = remember { mutableStateListOf<Eintrag>() }
    var aufgabeSeit by remember { mutableLongStateOf(startMs) }
    var restSekunden by remember { mutableIntStateOf(zeitSekunden) }
    var beendet by remember { mutableStateOf(false) }

    fun beenden() {
        if (beendet) return
        beendet = true
        val dauer = minOf(zeitSekunden, ((System.currentTimeMillis() - startMs + 500) / 1000).toInt())
        val offen = aufgaben.drop(eintraege.size).map { (aufgabe, _) -> Eintrag(aufgabe) }
        fertig(
            Testergebnis(
                profil.id, profil.anzeigename, beginn, rechenart, zahlenraum, zeitSekunden, dauer,
                Testergebnis.PLATTFORM, eintraege.toList() + offen,
            )
        )
    }

    LaunchedEffect(Unit) {
        while (!beendet) {
            restSekunden = maxOf(0, zeitSekunden - ((System.currentTimeMillis() - startMs) / 1000).toInt())
            if (restSekunden == 0) beenden()
            delay(250)
        }
    }

    val nr = eintraege.size
    if (nr >= anzahl) return
    val (aufgabe, antworten) = aufgaben[nr]

    Column(modifier = modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = abbrechen) { Text("⬅️", fontSize = 32.sp) }
            Text("${nr + 1} / $anzahl", fontSize = 24.sp)
            Text(
                "⏱️ ${minutenText(restSekunden)}",
                fontSize = 24.sp,
                color = if (restSekunden <= 10) Color(0xFFE63946) else Color.Unspecified,
                fontWeight = if (restSekunden <= 10) FontWeight.Bold else null,
            )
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
                            val jetzt = System.currentTimeMillis()
                            eintraege.add(Eintrag(aufgabe, antwort, ((jetzt - aufgabeSeit + 500) / 1000).toInt()))
                            aufgabeSeit = jetzt
                            if (eintraege.size == anzahl) beenden()
                        },
                        modifier = Modifier.size(width = 100.dp, height = 80.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Kaese),
                    ) {
                        Text("$antwort", fontSize = if (antwort >= 1000) 22.sp else 28.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

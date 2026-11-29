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
import de.rechenmaus.kern.Antwortart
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
    rechenarten: List<Rechenart>,
    zahlenraum: Int,
    antwortart: Antwortart,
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
        List(anzahl) { Aufgabe.erzeugenGemischt(rechenarten, zahlenraum).let { it to it.antwortmoeglichkeiten(zahlenraum) } }
    }
    val eintraege = remember { mutableStateListOf<Eintrag>() }
    var aufgabeSeit by remember { mutableLongStateOf(startMs) }
    var restSekunden by remember { mutableIntStateOf(zeitSekunden) }
    var beendet by remember { mutableStateOf(false) }
    var eingabe by remember { mutableStateOf("") }

    fun beenden() {
        if (beendet) return
        beendet = true
        val dauer = minOf(zeitSekunden, ((System.currentTimeMillis() - startMs + 500) / 1000).toInt())
        val offen = aufgaben.drop(eintraege.size).map { (aufgabe, _) -> Eintrag(aufgabe) }
        fertig(
            Testergebnis(
                profil.id, profil.anzeigename, beginn, rechenarten, zahlenraum, antwortart, zeitSekunden, dauer,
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

    fun waehle(antwort: Int) {
        val jetzt = System.currentTimeMillis()
        eintraege.add(Eintrag(aufgabe, antwort, ((jetzt - aufgabeSeit + 500) / 1000).toInt()))
        aufgabeSeit = jetzt
        eingabe = ""
        if (eintraege.size == anzahl) beenden()
    }

    Column(modifier = modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Zurueckknopf("Test abbrechen", abbrechen)
            Pille("${nr + 1} / $anzahl")
            Pille("⏱️ ${minutenText(restSekunden)}", if (restSekunden <= 10) Farben.Falsch else Farben.Schullila)
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(if (antwortart == Antwortart.EINGABE) 14.dp else 24.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Aufgabentext(aufgabe.text)
            if (antwortart == Antwortart.EINGABE) {
                Zahlenfeld(eingabe, { eingabe = it }, { waehle(eingabe.toInt()) }, zahlenraum)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    antworten.forEach { antwort -> Antwortknopf(antwort) { waehle(antwort) } }
                }
            }
        }
    }
}

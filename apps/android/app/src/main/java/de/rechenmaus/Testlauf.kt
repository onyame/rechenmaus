package de.rechenmaus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import de.rechenmaus.kern.Antwortart
import de.rechenmaus.kern.Aufgabe
import de.rechenmaus.kern.Eintrag
import de.rechenmaus.kern.Profil
import de.rechenmaus.kern.Rechenart
import de.rechenmaus.kern.Testergebnis
import de.rechenmaus.kern.Zustand
import de.rechenmaus.kern.minutenText
import de.rechenmaus.kern.zeitstempel
import kotlinx.coroutines.delay

/** Ansage für TalkBack; ändert sich nur an wenigen Zeitpunkten. */
private fun zeitansage(rest: Int): String = when {
    rest <= 0 -> "Die Zeit ist um"
    rest <= 10 -> "Noch 10 Sekunden"
    rest <= 30 -> "Noch 30 Sekunden"
    rest <= 60 -> "Noch 1 Minute"
    else -> ""
}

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
    // rememberSaveable: Der Test übersteht, wenn Android die App im Hintergrund beendet.
    // Die Uhr läuft dabei weiter, weil sie an der Startzeit hängt.
    val startMs = rememberSaveable { System.currentTimeMillis() }
    val beginn = rememberSaveable { zeitstempel() }
    val aufgaben = rememberSaveable(saver = listSaver(save = { it.map(Zustand::runde) }, restore = { it.map(Zustand::runde) })) {
        List(anzahl) { Aufgabe.erzeugenGemischt(rechenarten, zahlenraum).let { it to it.antwortmoeglichkeiten(zahlenraum) } }
    }
    val eintraege = rememberSaveable(
        saver = listSaver<SnapshotStateList<Eintrag>, String>(
            save = { it.map(Zustand::eintrag) },
            restore = { it.map(Zustand::eintrag).toMutableStateList() },
        ),
    ) { mutableStateListOf() }
    var aufgabeSeit by rememberSaveable { mutableLongStateOf(startMs) }
    var restSekunden by remember { mutableIntStateOf(zeitSekunden) }
    var beendet by rememberSaveable { mutableStateOf(false) }
    var eingabe by rememberSaveable { mutableStateOf("") }
    var abbrechenFragen by rememberSaveable { mutableStateOf(false) }

    // Zurück (Geste, Taste oder ⬅️) bricht nicht sofort ab, sondern fragt nach
    BackHandler { abbrechenFragen = true }
    if (abbrechenFragen) {
        AlertDialog(
            onDismissRequest = { abbrechenFragen = false },
            title = { Text("Test abbrechen?", fontWeight = FontWeight.ExtraBold, color = Farben.Schullila) },
            text = { Text("Der Test wird nicht gespeichert.", fontSize = 18.sp) },
            confirmButton = {
                TextButton(onClick = abbrechen) { Text("Abbrechen", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Farben.Falsch) }
            },
            dismissButton = {
                TextButton(onClick = { abbrechenFragen = false }) {
                    Text("Weiter rechnen", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Farben.Schullila)
                }
            },
            containerColor = Farben.Karte,
        )
    }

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

    Aufgabenseite(
        modifier = modifier,
        kopfzeile = {
            Zurueckknopf("Test abbrechen") { abbrechenFragen = true }
            Pille("${nr + 1} / $anzahl", modifier = Modifier.semantics { contentDescription = "Aufgabe ${nr + 1} von $anzahl" })
            Box {
                Pille(
                    minutenText(restSekunden),
                    if (restSekunden <= 10) Farben.Falsch else Farben.Schullila,
                    symbol = R.drawable.symbol_timer,
                    modifier = Modifier.semantics { contentDescription = "Restzeit ${minutenText(restSekunden)}" },
                )
                // TalkBack sagt die Restzeit nur bei 1 Minute, 30 und 10 Sekunden an, nicht jede Sekunde
                Box(Modifier.size(1.dp).semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = zeitansage(restSekunden)
                })
            }
        },
        aufgabe = { Aufgabentext(aufgabe.text) },
        antworten = { kompakt ->
            if (antwortart == Antwortart.EINGABE) {
                Zahlenfeld(eingabe, { eingabe = it }, { waehle(eingabe.toInt()) }, zahlenraum, kompakt)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    antworten.forEach { antwort -> Antwortknopf(antwort) { waehle(antwort) } }
                }
            }
        },
    )
}

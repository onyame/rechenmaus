package de.rechenmaus

import net.andreas_schreiber.rechenmaus.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.Text
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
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
import de.rechenmaus.kern.mengenbild
import kotlinx.coroutines.delay

private const val PAUSE_NACH_RICHTIG_MS = 1200L

// Rückmeldung als Zahl, damit sie das Beenden der App übersteht
private const val KEINE = 0
private const val SUPER = 1
private const val NOCH_MAL = 2

internal val RundenSpeicher = Saver<Pair<Aufgabe, List<Int>>, String>(save = { Zustand.runde(it) }, restore = { Zustand.runde(it) })

/** Erklärung nach einer falschen Antwort: Satz, Punkte und der Knopf zum Weiterrechnen. */
@Composable
private fun Erklaerungsansicht(aufgabe: Aufgabe, falsch: Int, nochMal: () -> Unit) {
    val satz = when (aufgabe.rechenart) {
        Rechenart.PLUS -> stringResource(R.string.erklaerung_plus, aufgabe.a, aufgabe.b, aufgabe.ergebnis)
        Rechenart.MINUS -> stringResource(R.string.erklaerung_minus, aufgabe.a, aufgabe.b, aufgabe.ergebnis)
        Rechenart.MAL -> stringResource(R.string.erklaerung_mal, aufgabe.a, aufgabe.b, aufgabe.ergebnis)
        Rechenart.GETEILT -> stringResource(R.string.erklaerung_geteilt, aufgabe.a, aufgabe.b, aufgabe.ergebnis)
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            stringResource(R.string.falsch_geschrieben, falsch, aufgabe.ergebnis),
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Farben.Falsch,
            textAlign = TextAlign.Center,
        )
        Text(
            satz,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Farben.Text,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        Mengendarstellung(aufgabe.mengenbild())
        Hauptknopf(stringResource(R.string.nochmal_rechnen), onClick = nochMal)
    }
}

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
    var rueckmeldung by rememberSaveable { mutableIntStateOf(KEINE) }
    // die falsche Antwort des Kindes, damit die Erklärung sie nennen kann; -1 = keine
    var falsch by rememberSaveable { mutableIntStateOf(-1) }
    var geloest by rememberSaveable { mutableStateOf(false) }
    var kaese by rememberSaveable { mutableIntStateOf(0) }
    var eingabe by rememberSaveable { mutableStateOf("") }

    val haptik = LocalHapticFeedback.current
    // Käse-Zähler hüpft bei jedem neuen Käsestück
    val kaeseGroesse = remember { Animatable(1f) }
    LaunchedEffect(kaese) {
        if (kaese > 0) {
            kaeseGroesse.animateTo(1.35f, tween(120))
            kaeseGroesse.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    fun antworten(antwort: Int) {
        if (geloest) return
        // kurze Vibration; folgt der Systemeinstellung „Vibration bei Berührung“
        haptik.performHapticFeedback(if (aufgabe.istRichtig(antwort)) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
        if (aufgabe.istRichtig(antwort)) {
            rueckmeldung = SUPER
            kaese++
            geloest = true
        } else {
            rueckmeldung = NOCH_MAL
            falsch = antwort
            eingabe = ""
        }
    }

    LaunchedEffect(geloest) {
        if (geloest) {
            delay(PAUSE_NACH_RICHTIG_MS)
            runde = Aufgabe.erzeugenGemischt(rechenarten, zahlenraum).let { it to it.antwortmoeglichkeiten(zahlenraum) }
            rueckmeldung = KEINE
            eingabe = ""
            geloest = false
        }
    }

    Column(modifier) {
        Leiste(
            titel = stringResource(R.string.modus_ueben),
            zurueck = zurueck,
            zurueckBeschreibung = stringResource(R.string.zurueck_zur_auswahl),
            aktionen = {
                val kaeseText = pluralStringResource(R.plurals.anzahl_kaese, kaese, kaese)
                Pille(
                    stringResource(R.string.kaese_pille, kaese),
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = kaeseGroesse.value
                            scaleY = kaeseGroesse.value
                        }
                        .clearAndSetSemantics { contentDescription = kaeseText },
                )
            },
        )
        Aufgabenseite(
            modifier = Modifier.weight(1f),
            kopfzeile = {},
            aufgabe = { Aufgabentext(aufgabe) },
        antworten = { kompakt ->
            if (rueckmeldung == NOCH_MAL) {
                Erklaerungsansicht(aufgabe, falsch) {
                    rueckmeldung = KEINE
                    eingabe = ""
                }
            } else if (antwortart == Antwortart.EINGABE) {
                Zahlenfeld(eingabe, { eingabe = it }, { antworten(eingabe.toInt()) }, zahlenraum, kompakt)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    antworten.forEach { antwort -> Antwortknopf(antwort) { antworten(antwort) } }
                }
            }
        },
        unten = {
            // Rückmeldung erscheint mit kurzem Aufploppen
            AnimatedContent(
                targetState = rueckmeldung,
                transitionSpec = { (fadeIn(tween(150)) + scaleIn(tween(150), initialScale = 0.8f)) togetherWith fadeOut(tween(100)) },
                label = "Rückmeldung",
            ) { art ->
                Text(
                    if (art == SUPER) stringResource(R.string.super_kaese) else "",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Farben.Richtig,
                    modifier = Modifier.heightIn(min = 36.dp).semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        },
    )
    }
}

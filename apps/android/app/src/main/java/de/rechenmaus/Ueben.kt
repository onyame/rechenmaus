package de.rechenmaus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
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
import kotlinx.coroutines.delay

private const val PAUSE_NACH_RICHTIG_MS = 1200L

// Rückmeldung als Zahl, damit sie das Beenden der App übersteht
private const val KEINE = 0
private const val SUPER = 1
private const val NOCH_MAL = 2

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
    var rueckmeldung by rememberSaveable { mutableIntStateOf(KEINE) }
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

    Aufgabenseite(
        modifier = modifier,
        kopfzeile = {
            Zurueckknopf(stringResource(R.string.zurueck_zur_auswahl), zurueck)
            val kaeseText = pluralStringResource(R.plurals.anzahl_kaese, kaese, kaese)
            Pille(
                "🧀 $kaese",
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = kaeseGroesse.value
                        scaleY = kaeseGroesse.value
                    }
                    .clearAndSetSemantics { contentDescription = kaeseText },
            )
        },
        aufgabe = { Aufgabentext(aufgabe) },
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
            // Rückmeldung erscheint mit kurzem Aufploppen
            AnimatedContent(
                targetState = rueckmeldung,
                transitionSpec = { (fadeIn(tween(150)) + scaleIn(tween(150), initialScale = 0.8f)) togetherWith fadeOut(tween(100)) },
                label = "Rückmeldung",
            ) { art ->
                Text(
                    when (art) {
                        SUPER -> stringResource(R.string.super_kaese)
                        NOCH_MAL -> stringResource(R.string.noch_mal)
                        else -> ""
                    },
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (art == SUPER) Farben.Richtig else Farben.Falsch,
                    modifier = Modifier.heightIn(min = 36.dp).semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        },
    )
}

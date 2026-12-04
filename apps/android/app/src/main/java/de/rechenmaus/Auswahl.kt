package de.rechenmaus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import de.rechenmaus.kern.ANZAHLEN
import de.rechenmaus.kern.Antwortart
import de.rechenmaus.kern.Profil
import de.rechenmaus.kern.Rechenart
import de.rechenmaus.kern.ZAHLENRAEUME
import de.rechenmaus.kern.ZEITEN_MINUTEN
import de.rechenmaus.kern.sortiereRechenarten
import de.rechenmaus.kern.zahlenraumFuer

enum class Modus { UEBEN, TEST }

data class Einstellung(
    val modus: Modus,
    val rechenarten: List<Rechenart>,
    val zahlenraum: Int,
    val antwortart: Antwortart,
    val anzahl: Int,
    val minuten: Int,
)

@Composable
fun Auswahl(
    profil: Profil,
    /** zuletzt gewählte Einstellung; beim ersten Mal Vorauswahl nach Jahrgang */
    letzte: Einstellung?,
    los: (Einstellung) -> Unit,
    meineTests: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var modus by remember { mutableStateOf(letzte?.modus ?: Modus.UEBEN) }
    var rechenarten by remember { mutableStateOf(letzte?.rechenarten ?: listOf(Rechenart.PLUS)) }
    var zahlenraum by remember { mutableIntStateOf(letzte?.zahlenraum ?: zahlenraumFuer(profil.jahrgangsstufe)) }
    var antwortart by remember { mutableStateOf(letzte?.antwortart ?: Antwortart.AUSWAHL) }
    var anzahl by remember { mutableIntStateOf(letzte?.anzahl ?: 10) }
    var minuten by remember { mutableIntStateOf(letzte?.minuten ?: 5) }

    val rechnenKarte: @Composable (Modifier) -> Unit = { karteModifier ->
        Karte(karteModifier) {
            Frage("🧮 Was möchtest du rechnen?")
            Text("Du kannst mehrere wählen.", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Farben.Lavendel)
            Wahlreihe {
                Rechenart.entries.forEach { r ->
                    Wahlknopf(r.zeichen, r.bezeichnung, r in rechenarten, Modifier.weight(1f)) {
                        // Mehrfachauswahl: an- und abwählen, mindestens eine Rechenart bleibt gewählt
                        rechenarten = when {
                            r !in rechenarten -> sortiereRechenarten(rechenarten + r)
                            rechenarten.size > 1 -> rechenarten - r
                            else -> rechenarten
                        }
                    }
                }
            }
            Frage("🔢 Bis zu welcher Zahl?")
            Wahlreihe {
                ZAHLENRAEUME.forEach { n -> Wahlknopf("$n", "bis", n == zahlenraum, Modifier.weight(1f)) { zahlenraum = n } }
            }
            Frage("✍️ Wie möchtest du antworten?")
            Wahlreihe {
                Wahlknopf("👆", "Auswählen", antwortart == Antwortart.AUSWAHL, Modifier.width(96.dp)) { antwortart = Antwortart.AUSWAHL }
                Wahlknopf("🔢", "Eintippen", antwortart == Antwortart.EINGABE, Modifier.width(96.dp)) { antwortart = Antwortart.EINGABE }
            }
        }
    }

    val testKarte: @Composable (Modifier) -> Unit = { karteModifier ->
        Karte(karteModifier) {
            Frage("📋 Wie viele Aufgaben?")
            Wahlreihe {
                ANZAHLEN.forEach { n -> Wahlknopf("$n", "Aufgaben", n == anzahl, Modifier.weight(1f)) { anzahl = n } }
            }
            Frage("⏱️ Wie viel Zeit?")
            Wahlreihe {
                ZEITEN_MINUTEN.forEach { m -> Wahlknopf("$m", "Minuten", m == minuten, Modifier.weight(1f)) { minuten = m } }
            }
        }
    }

    BoxWithConstraints(modifier) {
        // Tablet im Testmodus: Rechnen- und Test-Karte nebeneinander
        val nebeneinander = maxWidth >= 720.dp && modus == Modus.TEST
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Kopf("Hallo ${profil.anzeigename}! 🐭")
            Wahlreihe {
                Wahlknopf("🏋️", "Üben", modus == Modus.UEBEN, Modifier.width(96.dp)) { modus = Modus.UEBEN }
                Wahlknopf("📝", "Test", modus == Modus.TEST, Modifier.width(96.dp)) { modus = Modus.TEST }
            }
            if (nebeneinander) {
                Row(Modifier.widthIn(max = 1060.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    rechnenKarte(Modifier.weight(1f))
                    testKarte(Modifier.weight(1f))
                }
            } else {
                rechnenKarte(Modifier)
                if (modus == Modus.TEST) testKarte(Modifier)
            }
            Hauptknopf("Los geht's", R.drawable.symbol_play_arrow) { los(Einstellung(modus, rechenarten, zahlenraum, antwortart, anzahl, minuten)) }
            Nebenknopf("📊 Meine Tests", meineTests)
        }
    }
}

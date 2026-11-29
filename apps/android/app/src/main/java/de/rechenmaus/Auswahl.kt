package de.rechenmaus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.rechenmaus.kern.ANZAHLEN
import de.rechenmaus.kern.Profil
import de.rechenmaus.kern.Rechenart
import de.rechenmaus.kern.ZAHLENRAEUME
import de.rechenmaus.kern.ZEITEN_MINUTEN
import de.rechenmaus.kern.zahlenraumFuer

enum class Modus { UEBEN, TEST }

data class Einstellung(
    val modus: Modus,
    val rechenart: Rechenart,
    val zahlenraum: Int,
    val anzahl: Int,
    val minuten: Int,
)

@Composable
fun Auswahl(profil: Profil, los: (Einstellung) -> Unit, meineTests: () -> Unit, modifier: Modifier = Modifier) {
    var modus by remember { mutableStateOf(Modus.UEBEN) }
    var rechenart by remember { mutableStateOf(Rechenart.PLUS) }
    var zahlenraum by remember { mutableIntStateOf(zahlenraumFuer(profil.jahrgangsstufe)) }
    var anzahl by remember { mutableIntStateOf(10) }
    var minuten by remember { mutableIntStateOf(5) }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Kopf("Hallo ${profil.anzeigename}! 🐭")
        Wahlreihe {
            Wahlknopf("🏋️", "Üben", modus == Modus.UEBEN, Modifier.width(96.dp)) { modus = Modus.UEBEN }
            Wahlknopf("📝", "Test", modus == Modus.TEST, Modifier.width(96.dp)) { modus = Modus.TEST }
        }
        Karte {
            Frage("🧮 Was möchtest du rechnen?")
            Wahlreihe {
                Rechenart.entries.forEach { r ->
                    Wahlknopf(r.zeichen, r.bezeichnung, r == rechenart, Modifier.weight(1f)) { rechenart = r }
                }
            }
            Frage("🔢 Bis zu welcher Zahl?")
            Wahlreihe {
                ZAHLENRAEUME.forEach { n -> Wahlknopf("$n", "bis", n == zahlenraum, Modifier.weight(1f)) { zahlenraum = n } }
            }
        }
        if (modus == Modus.TEST) {
            Karte {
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
        Hauptknopf("Los geht's! ▶️") { los(Einstellung(modus, rechenart, zahlenraum, anzahl, minuten)) }
        Nebenknopf("📊 Meine Tests", meineTests)
    }
}

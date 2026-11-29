package de.rechenmaus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.ANZAHLEN
import de.rechenmaus.kern.Profil
import de.rechenmaus.kern.Rechenart
import de.rechenmaus.kern.ZAHLENRAEUME
import de.rechenmaus.kern.ZEITEN_MINUTEN
import de.rechenmaus.kern.zahlenraumFuer

internal val Gewaehlt = Color(0xFFE76F51)
internal val Los = Color(0xFF2A9D8F)

/** Großer Auswahlknopf mit Hauptzeile und kleiner Beschriftung darunter. */
@Composable
internal fun Wahlknopf(oben: String, unten: String, gewaehlt: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(76.dp),
        contentPadding = PaddingValues(4.dp),
        shape = RoundedCornerShape(20.dp),
        border = if (gewaehlt) BorderStroke(4.dp, Color(0xFF3D2C1E)) else null,
        colors = ButtonDefaults.buttonColors(containerColor = if (gewaehlt) Gewaehlt else Kaese),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(oben, fontSize = if (oben.length > 3) 22.sp else 28.sp, maxLines = 1)
            Text(unten, fontSize = 12.sp, maxLines = 1)
        }
    }
}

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
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("🐭 Hallo ${profil.anzeigename}!", fontSize = 32.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Wahlknopf("🏋️", "Üben", modus == Modus.UEBEN) { modus = Modus.UEBEN }
            Wahlknopf("📝", "Test", modus == Modus.TEST) { modus = Modus.TEST }
        }
        Text("🧮 Was möchtest du rechnen?", fontSize = 22.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Rechenart.entries.forEach { r ->
                Wahlknopf(r.zeichen, r.bezeichnung, r == rechenart) { rechenart = r }
            }
        }
        Text("🔢 Bis zu welcher Zahl?", fontSize = 22.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ZAHLENRAEUME.forEach { n ->
                Wahlknopf("$n", "bis", n == zahlenraum) { zahlenraum = n }
            }
        }
        if (modus == Modus.TEST) {
            Text("📋 Wie viele Aufgaben?", fontSize = 22.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ANZAHLEN.forEach { n -> Wahlknopf("$n", "Aufgaben", n == anzahl) { anzahl = n } }
            }
            Text("⏱️ Wie viel Zeit?", fontSize = 22.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ZEITEN_MINUTEN.forEach { m -> Wahlknopf("$m", "Minuten", m == minuten) { minuten = m } }
            }
        }
        Button(
            onClick = { los(Einstellung(modus, rechenart, zahlenraum, anzahl, minuten)) },
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Los),
        ) {
            Text("Los geht's! ▶️", fontSize = 26.sp, modifier = Modifier.padding(8.dp))
        }
        OutlinedButton(onClick = meineTests, shape = RoundedCornerShape(16.dp)) {
            Text("📊 Meine Tests", fontSize = 20.sp, color = Los)
        }
    }
}

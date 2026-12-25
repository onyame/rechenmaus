package de.rechenmaus

import net.andreas_schreiber.rechenmaus.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.zifferAnhaengen

private val DunkelGruen = Color(0xFF0F4D29)

/** Großes Zahlenfeld zum Eintippen des Ergebnisses. `kompakt`: kleinere Tasten bei wenig Höhe. */
@Composable
fun Zahlenfeld(eingabe: String, aendern: (String) -> Unit, fertig: () -> Unit, zahlenraum: Int, kompakt: Boolean = false) {
    val abstand = if (kompakt) 6.dp else 10.dp
    val groesse = if (kompakt) DpSize(80.dp, 50.dp) else DpSize(84.dp, 62.dp)
    val antwortText = stringResource(R.string.deine_antwort, eingabe)
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(abstand)) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Farben.Karte,
            border = BorderStroke(4.dp, Farben.Kaese),
            modifier = Modifier.widthIn(min = 150.dp).clearAndSetSemantics { contentDescription = antwortText },
        ) {
            Box(Modifier.padding(horizontal = 20.dp).height(if (kompakt) 46.dp else 58.dp), contentAlignment = Alignment.Center) {
                PassenderText(eingabe.ifEmpty { " " }, if (kompakt) 34.sp else 44.sp, Farben.Schullila, FontWeight.Black)
            }
        }
        listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)).forEach { reihe ->
            Row(horizontalArrangement = Arrangement.spacedBy(abstand)) {
                reihe.forEach { z -> Taste(groesse, onClick = { aendern(zifferAnhaengen(eingabe, z, zahlenraum)) }) { Ziffer("$z") } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(abstand)) {
            Taste(groesse, Farben.LavendelHell, Farben.Lavendel, onClick = { aendern(eingabe.dropLast(1)) }) {
                Icon(painterResource(R.drawable.symbol_backspace), contentDescription = stringResource(R.string.loeschen), tint = Farben.Schullila, modifier = Modifier.size(30.dp))
            }
            Taste(groesse, onClick = { aendern(zifferAnhaengen(eingabe, 0, zahlenraum)) }) { Ziffer("0") }
            Taste(groesse, Farben.Richtig, DunkelGruen, aktiv = eingabe.isNotEmpty(), onClick = fertig) {
                Icon(painterResource(R.drawable.symbol_check), contentDescription = stringResource(R.string.fertig), tint = Color.White, modifier = Modifier.size(34.dp))
            }
        }
    }
}

@Composable
private fun Ziffer(text: String) {
    PassenderText(text, 30.sp, Farben.Schullila)
}

@Composable
private fun Taste(
    groesse: DpSize,
    flaeche: Color = Farben.Kaese,
    sockel: Color = Farben.KaeseDunkel,
    aktiv: Boolean = true,
    onClick: () -> Unit,
    inhalt: @Composable () -> Unit,
) {
    val form = RoundedCornerShape(20.dp)
    val haptik = LocalHapticFeedback.current
    Box(Modifier.size(groesse.width, groesse.height + 6.dp)) {
        Surface(shape = form, color = if (aktiv) sockel else Color.Transparent, modifier = Modifier.size(groesse.width, groesse.height + 6.dp)) {}
        Surface(
            onClick = {
                haptik.performHapticFeedback(HapticFeedbackType.KeyboardTap)
                onClick()
            },
            enabled = aktiv,
            shape = form,
            color = if (aktiv) flaeche else flaeche.copy(alpha = 0.35f),
            modifier = Modifier.size(groesse),
        ) {
            Box(contentAlignment = Alignment.Center) { inhalt() }
        }
    }
}

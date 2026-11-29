package de.rechenmaus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.zifferAnhaengen

private val DunkelGruen = Color(0xFF0F4D29)

/** Großes Zahlenfeld zum Eintippen des Ergebnisses. */
@Composable
fun Zahlenfeld(eingabe: String, aendern: (String) -> Unit, fertig: () -> Unit, zahlenraum: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Farben.Karte,
            border = BorderStroke(4.dp, Farben.Kaese),
            modifier = Modifier.widthIn(min = 150.dp).semantics { contentDescription = "Deine Antwort: $eingabe" },
        ) {
            Text(
                eingabe.ifEmpty { " " },
                fontSize = 44.sp,
                fontWeight = FontWeight.Black,
                color = Farben.Schullila,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9)).forEach { reihe ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                reihe.forEach { z -> Taste("$z") { aendern(zifferAnhaengen(eingabe, z, zahlenraum)) } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Taste("⌫", Farben.LavendelHell, Farben.Lavendel, beschreibung = "Löschen") { aendern(eingabe.dropLast(1)) }
            Taste("0") { aendern(zifferAnhaengen(eingabe, 0, zahlenraum)) }
            Taste("✔", Farben.Richtig, DunkelGruen, Color.White, aktiv = eingabe.isNotEmpty(), beschreibung = "Fertig", onClick = fertig)
        }
    }
}

@Composable
private fun Taste(
    text: String,
    flaeche: Color = Farben.Kaese,
    sockel: Color = Farben.KaeseDunkel,
    schrift: Color = Farben.Schullila,
    aktiv: Boolean = true,
    beschreibung: String? = null,
    onClick: () -> Unit,
) {
    val form = RoundedCornerShape(20.dp)
    Box(Modifier.size(width = 84.dp, height = 68.dp)) {
        Surface(shape = form, color = if (aktiv) sockel else Color.Transparent, modifier = Modifier.size(width = 84.dp, height = 68.dp)) {}
        Surface(
            onClick = onClick,
            enabled = aktiv,
            shape = form,
            color = if (aktiv) flaeche else flaeche.copy(alpha = 0.35f),
            contentColor = schrift,
            modifier = Modifier.size(width = 84.dp, height = 62.dp).semantics { if (beschreibung != null) contentDescription = beschreibung },
        ) {
            Box(contentAlignment = Alignment.Center) { Text(text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold) }
        }
    }
}

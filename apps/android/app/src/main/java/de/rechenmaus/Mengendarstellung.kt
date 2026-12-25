package de.rechenmaus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.Mengenbild

/**
 * Zeichnet die Rechnung mit Punkten: Mengen stehen in Rahmen, dazwischen die Zeichen.
 * Der erklärende Text steht darüber; das Bild ist Schmuck und wird für TalkBack ausgeblendet.
 */
@Composable
fun Mengendarstellung(bild: Mengenbild, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clearAndSetSemantics { },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (bild) {
            // a + b = a + b: zwei Mengen nebeneinander, danach das Ergebnis als Menge
            is Mengenbild.Zusammenlegen -> FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            ) {
                Menge(bild.a, Farben.Schullila)
                Zeichen("+")
                Menge(bild.b, Farben.KaeseDunkel)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Zeichen("=")
                    Menge(bild.a + bild.b, Farben.Lavendel)
                }
            }

            // a − b = Rest: die weggenommenen Punkte sind hohl
            is Mengenbild.Wegnehmen -> FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            ) {
                Rahmen(Farben.Schullila) {
                    Zahl(bild.a - bild.b, Farben.Schullila)
                    Zahl(bild.b, Farben.Falsch, hohl = true)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Zeichen("=")
                    Menge(bild.a - bild.b, Farben.Schullila)
                }
            }

            // Gruppen: je ein Rahmen mit gleich vielen Punkten
            is Mengenbild.Gruppen -> FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            ) {
                repeat(bild.anzahl) {
                    Menge(bild.je, Farben.Schullila)
                }
            }
        }
    }
}

/** Eine Menge in einem Rahmen, damit man sie als Ganzes sieht. */
@Composable
private fun Menge(n: Int, farbe: Color) {
    Rahmen(farbe) {
        // Null ist eine leere Menge; ein leerer Rahmen allein wäre schwer zu lesen
        if (n == 0) Text("0", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = farbe)
        else Zahl(n, farbe)
    }
}

@Composable
private fun Rahmen(farbe: Color, inhalt: @Composable () -> Unit) {
    Box(
        Modifier
            .border(2.dp, farbe, RoundedCornerShape(14.dp))
            .padding(8.dp),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            inhalt()
        }
    }
}

@Composable
private fun Zeichen(text: String) {
    Text(
        text,
        fontSize = 32.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Farben.Schullila,
    )
}

/** Zehner-Bündel als lange Stangen, Einer als einzelne Punkte. */
@Composable
private fun Zahl(n: Int, farbe: Color, hohl: Boolean = false) {
    repeat(n / 10) { Stange(farbe, hohl) }
    repeat(n % 10) { Punkt(farbe, hohl) }
}

@Composable
private fun Stange(farbe: Color, hohl: Boolean) {
    val form = RoundedCornerShape(4.dp)
    Box(
        Modifier
            .size(width = 14.dp, height = 44.dp)
            .clip(form)
            .then(if (hohl) Modifier.border(2.dp, farbe, form) else Modifier.background(farbe)),
    )
}

@Composable
private fun Punkt(farbe: Color, hohl: Boolean) {
    Box(
        Modifier
            .size(18.dp)
            .clip(CircleShape)
            .then(if (hohl) Modifier.border(2.dp, farbe, CircleShape) else Modifier.background(farbe)),
    )
}

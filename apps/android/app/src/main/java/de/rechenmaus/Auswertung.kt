package de.rechenmaus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.Bewertung
import de.rechenmaus.kern.Testergebnis
import de.rechenmaus.kern.minutenText
import de.rechenmaus.kern.rechenartenText

@Composable
fun Auswertung(test: Testergebnis, fertig: () -> Unit, modifier: Modifier = Modifier) {
    val z = test.zusammenfassung

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(if (z.offen > 0) "⏰ Die Zeit ist um!" else "🎉 Geschafft!", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Farben.Schullila)
        Text("${z.richtig} von ${z.aufgaben} richtig", fontSize = 40.sp, fontWeight = FontWeight.Black, color = Farben.Schullila)
        Text("🧀".repeat(z.richtig).ifEmpty { "🐭" }, fontSize = 26.sp, textAlign = TextAlign.Center)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("✓ ${z.richtig} richtig", color = Farben.Richtig, fontWeight = FontWeight.Bold)
            Text("✗ ${z.falsch} falsch", color = Farben.Falsch, fontWeight = FontWeight.Bold)
            Text("⏰ ${z.offen} offen", color = Farben.Offen, fontWeight = FontWeight.Bold)
        }
        Text(
            "${rechenartenText(test.rechenarten)} bis ${test.zahlenraum} · ${test.antwortart.text} · ⏱️ ${minutenText(test.dauerSekunden)} von ${minutenText(test.zeitSekunden)} Minuten",
            color = Farben.Lavendel,
            fontSize = 14.sp,
        )
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Farben.Karte,
            shadowElevation = 3.dp,
            modifier = Modifier.weight(1f).widthIn(max = 520.dp),
        ) {
            LazyColumn {
                item { Tabellenkopf("Nr.", "Aufgabe", "Antwort", "") }
                itemsIndexed(test.eintraege) { i, e ->
                    val a = e.aufgabe
                    Tabellenzeile(i, "${i + 1}", "${a.a} ${a.rechenart.zeichen} ${a.b} = ${a.ergebnis}", "${e.antwort ?: "–"}", bewertung = e.bewertung)
                }
            }
        }
        Hauptknopf("Fertig ✔️", onClick = fertig)
    }
}

private val Spalten = listOf(0.6f, 2.2f, 1.2f, 0.6f)

@Composable
fun Tabellenkopf(vararg titel: String) {
    Row(Modifier.fillMaxWidth().background(Farben.Schullila).padding(horizontal = 14.dp, vertical = 10.dp)) {
        titel.forEachIndexed { i, t ->
            Text(t, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(Spalten[i]))
        }
    }
}

/**
 * Farbige Zeichen statt ✅/❌: Die Emoji-Schrift älterer Android-Versionen (z. B. Android 9)
 * zeigt ✅ nur als blassen grauen Haken.
 */
private fun anzeige(b: Bewertung): Pair<String, Color> = when (b) {
    Bewertung.RICHTIG -> "✓" to Farben.Richtig
    Bewertung.FALSCH -> "✗" to Farben.Falsch
    Bewertung.OFFEN -> "⏰" to Farben.Offen
}

@Composable
fun Tabellenzeile(nr: Int, vararg zellen: String, bewertung: Bewertung? = null) {
    Row(
        Modifier.fillMaxWidth()
            .background(if (nr % 2 == 1) Farben.LavendelHell else Farben.Karte)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        zellen.forEachIndexed { i, z ->
            Text(z, fontSize = 17.sp, maxLines = 2, color = Farben.Text, modifier = Modifier.weight(Spalten[i]))
        }
        if (bewertung != null) {
            val (zeichen, farbe) = anzeige(bewertung)
            Text(zeichen, fontSize = 20.sp, fontWeight = FontWeight.Black, color = farbe, modifier = Modifier.weight(Spalten[zellen.size]))
        }
    }
}

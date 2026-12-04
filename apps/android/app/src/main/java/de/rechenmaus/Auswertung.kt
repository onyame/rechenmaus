package de.rechenmaus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.Bewertung
import de.rechenmaus.kern.Testergebnis
import de.rechenmaus.kern.minutenText
import de.rechenmaus.kern.rechenartenText

/** Symbol, Farbe und Beschreibung je Bewertung (Material Symbols statt Emojis). */
private fun anzeige(b: Bewertung): Triple<Int, Color, String> = when (b) {
    Bewertung.RICHTIG -> Triple(R.drawable.symbol_check_circle, Farben.Richtig, "richtig")
    Bewertung.FALSCH -> Triple(R.drawable.symbol_cancel, Farben.Falsch, "falsch")
    Bewertung.OFFEN -> Triple(R.drawable.symbol_schedule, Farben.Offen, "nicht beantwortet")
}

@Composable
fun Auswertung(test: Testergebnis, fertig: () -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        // Querformat: links die Zusammenfassung, rechts die Aufgabenliste
        if (maxWidth > maxHeight && maxHeight < 600.dp) {
            Row(Modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(
                    Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Zusammenfassung(test)
                    Hauptknopf("Fertig", R.drawable.symbol_check, onClick = fertig)
                }
                Aufgabenliste(test, Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(
                Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Zusammenfassung(test)
                Aufgabenliste(test, Modifier.weight(1f))
                Hauptknopf("Fertig", R.drawable.symbol_check, onClick = fertig)
            }
        }
    }
}

@Composable
private fun ColumnScope.Zusammenfassung(test: Testergebnis) {
    val z = test.zusammenfassung
    Text(if (z.offen > 0) "⏰ Die Zeit ist um!" else "🎉 Geschafft!", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Farben.Schullila)
    Text("${z.richtig} von ${z.aufgaben} richtig", fontSize = 40.sp, fontWeight = FontWeight.Black, color = Farben.Schullila, textAlign = TextAlign.Center)
    Text(
        "🧀".repeat(z.richtig).ifEmpty { "🐭" },
        fontSize = 26.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.clearAndSetSemantics { contentDescription = "${z.richtig} Käsestücke" },
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SymbolText(R.drawable.symbol_check_circle, "${z.richtig} richtig", Farben.Richtig)
        SymbolText(R.drawable.symbol_cancel, "${z.falsch} falsch", Farben.Falsch)
        SymbolText(R.drawable.symbol_schedule, "${z.offen} offen", Farben.Offen)
    }
    Text(
        "${rechenartenText(test.rechenarten)} bis ${test.zahlenraum} · ${test.antwortart.text}\n" +
            "Zeit: ${minutenText(test.dauerSekunden)} von ${minutenText(test.zeitSekunden)} Minuten",
        color = Farben.Lavendel,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun Aufgabenliste(test: Testergebnis, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(28.dp), color = Farben.Karte, shadowElevation = 3.dp, modifier = modifier.widthIn(max = 520.dp)) {
        LazyColumn {
            item { Tabellenkopf("Nr.", "Aufgabe", "Antwort", "") }
            itemsIndexed(test.eintraege) { i, e ->
                val a = e.aufgabe
                Tabellenzeile(i, "${i + 1}", "${a.a} ${a.rechenart.zeichen} ${a.b} = ${a.ergebnis}", "${e.antwort ?: "–"}", bewertung = e.bewertung)
            }
        }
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

@Composable
fun Tabellenzeile(nr: Int, vararg zellen: String, bewertung: Bewertung? = null) {
    Row(
        Modifier.fillMaxWidth()
            .background(if (nr % 2 == 1) Farben.LavendelHell else Farben.Karte)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        zellen.forEachIndexed { i, z ->
            Text(z, fontSize = 17.sp, maxLines = 2, color = Farben.Text, modifier = Modifier.weight(Spalten[i]))
        }
        if (bewertung != null) {
            val (symbol, farbe, text) = anzeige(bewertung)
            Icon(
                painterResource(symbol),
                contentDescription = text,
                tint = farbe,
                modifier = Modifier.weight(Spalten[zellen.size]).size(24.dp).semantics { contentDescription = text },
            )
        }
    }
}

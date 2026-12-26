package de.rechenmaus

import net.andreas_schreiber.rechenmaus.R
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.heading
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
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

/** Symbol, Farbe und Beschreibung je Bewertung (Material Symbols statt Emojis). */
private fun anzeige(b: Bewertung): Triple<Int, Color, Int> = when (b) {
    Bewertung.RICHTIG -> Triple(R.drawable.symbol_check_circle, Farben.Richtig, R.string.bewertung_richtig)
    Bewertung.FALSCH -> Triple(R.drawable.symbol_cancel, Farben.Falsch, R.string.bewertung_falsch)
    Bewertung.OFFEN -> Triple(R.drawable.symbol_schedule, Farben.Offen, R.string.bewertung_offen)
}

@Composable
fun Auswertung(test: Testergebnis, fertig: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Leiste(titel = stringResource(R.string.ergebnis_titel), zurueck = fertig, zurueckBeschreibung = stringResource(R.string.zurueck_zur_auswahl))
    BoxWithConstraints(Modifier.weight(1f)) {
        // Querformat: links die Zusammenfassung, rechts die Aufgabenliste
        if (maxWidth > maxHeight && maxHeight < 600.dp) {
            Row(Modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(
                    Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Zusammenfassung(test)
                    Hauptknopf(stringResource(R.string.fertig), R.drawable.symbol_check, onClick = fertig)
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
                Hauptknopf(stringResource(R.string.fertig), R.drawable.symbol_check, onClick = fertig)
            }
        }
    }
    }
}

@Composable
private fun ColumnScope.Zusammenfassung(test: Testergebnis) {
    val z = test.zusammenfassung
    Text(
        stringResource(if (z.offen > 0) R.string.zeit_um else R.string.geschafft),
        style = MaterialTheme.typography.headlineSmall,
        color = Farben.Schullila,
        modifier = Modifier.semantics { heading() },
    )
    Text(stringResource(R.string.richtig_von, z.richtig, z.aufgaben), fontSize = 40.sp, fontWeight = FontWeight.Black, color = Farben.Schullila, textAlign = TextAlign.Center)
    val kaeseText = pluralStringResource(R.plurals.anzahl_kaese, z.richtig, z.richtig)
    Text(
        stringResource(R.string.kaese_schmuck).repeat(z.richtig).ifEmpty { stringResource(R.string.maus_schmuck) },
        fontSize = 26.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.clearAndSetSemantics { contentDescription = kaeseText },
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SymbolText(R.drawable.symbol_check_circle, stringResource(R.string.anzahl_richtig, z.richtig), Farben.Richtig)
        SymbolText(R.drawable.symbol_cancel, stringResource(R.string.anzahl_falsch, z.falsch), Farben.Falsch)
        SymbolText(R.drawable.symbol_schedule, stringResource(R.string.anzahl_offen, z.offen), Farben.Offen)
    }
    Text(
        stringResource(R.string.aufgaben_bis, rechenartenAnzeige(test.rechenarten), test.zahlenraum) + " · " + test.antwortart.anzeige() + "\n" +
            stringResource(R.string.zeit_von, minutenText(test.dauerSekunden), minutenText(test.zeitSekunden)),
        color = Farben.Lavendel,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun Aufgabenliste(test: Testergebnis, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(28.dp), color = Farben.Karte, shadowElevation = 3.dp, modifier = modifier.widthIn(max = 520.dp)) {
        LazyColumn {
            item { Tabellenkopf(stringResource(R.string.spalte_nr), stringResource(R.string.spalte_aufgabe), stringResource(R.string.spalte_antwort), "") }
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
            val (symbol, farbe, textId) = anzeige(bewertung)
            val text = stringResource(textId)
            Icon(
                painterResource(symbol),
                contentDescription = text,
                tint = farbe,
                modifier = Modifier.weight(Spalten[zellen.size]).size(24.dp).semantics { contentDescription = text },
            )
        }
    }
}

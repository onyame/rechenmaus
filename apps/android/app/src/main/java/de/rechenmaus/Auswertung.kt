package de.rechenmaus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.Testergebnis
import de.rechenmaus.kern.minutenText

@Composable
fun Auswertung(test: Testergebnis, fertig: () -> Unit, modifier: Modifier = Modifier) {
    val z = test.zusammenfassung

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(if (z.offen > 0) "⏰ Die Zeit ist um!" else "🎉 Geschafft!", fontSize = 32.sp)
        Text("${z.richtig} von ${z.aufgaben} richtig", fontSize = 36.sp, fontWeight = FontWeight.Bold)
        Text("🧀".repeat(z.richtig).ifEmpty { "🐭" }, fontSize = 24.sp, textAlign = TextAlign.Center)
        Text(
            "✅ ${z.richtig} richtig · ❌ ${z.falsch} falsch · ⏰ ${z.offen} offen\n" +
                "${test.rechenart.bezeichnung} bis ${test.zahlenraum} · ⏱️ ${minutenText(test.dauerSekunden)} von ${minutenText(test.zeitSekunden)} Minuten",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
        )
        LazyColumn(modifier = Modifier.weight(1f).widthIn(max = 480.dp)) {
            itemsIndexed(test.eintraege) { i, e ->
                val a = e.aufgabe
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("${i + 1}.", fontSize = 18.sp, modifier = Modifier.widthIn(min = 32.dp))
                    Text("${a.a} ${a.rechenart.zeichen} ${a.b} = ${a.ergebnis}", fontSize = 18.sp, modifier = Modifier.weight(1f))
                    Text("${e.antwort ?: "–"}", fontSize = 18.sp)
                    Text(e.bewertung.zeichen, fontSize = 18.sp)
                }
                HorizontalDivider()
            }
        }
        Button(onClick = fertig, shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = Los)) {
            Text("Fertig ✔️", fontSize = 24.sp, modifier = Modifier.padding(8.dp))
        }
    }
}

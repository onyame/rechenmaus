package de.rechenmaus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.Profil
import de.rechenmaus.kern.Speicher
import de.rechenmaus.kern.datumText
import de.rechenmaus.kern.minutenText

@Composable
fun Testuebersicht(profil: Profil, speicher: Speicher, zurueck: () -> Unit, modifier: Modifier = Modifier) {
    val tests = remember(profil.id) { speicher.testsLaden(profil.id) }

    Column(modifier = modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth()) {
            TextButton(onClick = zurueck) { Text("⬅️", fontSize = 32.sp) }
        }
        Text("📊 Meine Tests", fontSize = 32.sp)
        if (tests.isEmpty()) {
            Text("Noch keine Tests. 🐭", fontSize = 22.sp, modifier = Modifier.padding(top = 24.dp))
        }
        LazyColumn(modifier = Modifier.widthIn(max = 520.dp).padding(top = 12.dp)) {
            items(tests, key = { it.beginn }) { t ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(datumText(t.beginn), fontSize = 16.sp)
                        Text("${t.rechenart.bezeichnung} bis ${t.zahlenraum}", fontSize = 14.sp)
                    }
                    Text("${t.richtig} / ${t.aufgaben}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("⏱️ ${minutenText(t.dauerSekunden)}", fontSize = 16.sp)
                }
                HorizontalDivider()
            }
        }
    }
}

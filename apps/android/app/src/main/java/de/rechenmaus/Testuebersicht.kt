package de.rechenmaus

import net.andreas_schreiber.rechenmaus.R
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
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.Antwortart
import de.rechenmaus.kern.Profil
import de.rechenmaus.kern.Speicher
import de.rechenmaus.kern.datumText
import de.rechenmaus.kern.minutenText

@Composable
fun Testuebersicht(profil: Profil, speicher: Speicher, zurueck: () -> Unit, modifier: Modifier = Modifier) {
    val tests = remember(profil.id) { speicher.testsLaden(profil.id) }

    Column(modifier = modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth()) { Zurueckknopf(stringResource(R.string.zurueck_zur_auswahl), zurueck) }
        Text(
            stringResource(R.string.meine_tests),
            style = MaterialTheme.typography.headlineMedium,
            color = Farben.Schullila,
            modifier = Modifier.semantics { heading() },
        )
        if (tests.isEmpty()) {
            Text(stringResource(R.string.noch_keine_tests), fontSize = 22.sp, color = Farben.Schullila, modifier = Modifier.padding(top = 24.dp))
            return@Column
        }
        Surface(shape = RoundedCornerShape(28.dp), color = Farben.Karte, shadowElevation = 3.dp, modifier = Modifier.widthIn(max = 560.dp)) {
            LazyColumn {
                itemsIndexed(tests, key = { _, t -> t.beginn }) { i, t ->
                    Row(
                        Modifier.fillMaxWidth()
                            .background(if (i % 2 == 1) Farben.LavendelHell else Farben.Karte)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(datumText(t.beginn), fontSize = 16.sp, color = Farben.Text)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.aufgaben_bis, rechenartenAnzeige(t.rechenarten), t.zahlenraum), fontSize = 14.sp, color = Farben.Lavendel)
                                if (t.antwortart == Antwortart.EINGABE) {
                                    Icon(
                                        painterResource(R.drawable.symbol_dialpad),
                                        contentDescription = stringResource(R.string.antwort_eintippen),
                                        tint = Farben.Lavendel,
                                        modifier = Modifier.padding(start = 4.dp).size(16.dp),
                                    )
                                }
                            }
                        }
                        Text(stringResource(R.string.richtig_kurz, t.richtig, t.aufgaben), fontSize = 22.sp, fontWeight = FontWeight.Black, color = Farben.Schullila)
                        SymbolText(R.drawable.symbol_timer, minutenText(t.dauerSekunden), Farben.Text, 18.dp)
                    }
                }
            }
        }
    }
}

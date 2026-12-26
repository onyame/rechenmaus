package de.rechenmaus

import net.andreas_schreiber.rechenmaus.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.JAHRGANGSSTUFEN
import de.rechenmaus.kern.MAX_NAMENSLAENGE
import de.rechenmaus.kern.Profil
import de.rechenmaus.kern.bereinigeName
import de.rechenmaus.kern.jahrgangsname
import java.time.LocalDate

@Composable
fun Anmeldung(fertig: (Profil) -> Unit, modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("") }
    var stufe by remember { mutableStateOf<Int?>(null) }
    val bereit = bereinigeName(name).isNotEmpty() && stufe != null

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GrossesLogo()
        Text(
            stringResource(R.string.hallo),
            style = MaterialTheme.typography.headlineLarge,
            color = Farben.Schullila,
            modifier = Modifier.semantics { heading() },
        )
        Karte {
            // Die Frage ist das Label des Feldes: TalkBack liest den Namen als Feldbeschriftung vor
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= MAX_NAMENSLAENGE) name = it },
                label = { Text(ohneSchmuck(stringResource(R.string.frage_name)), fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                singleLine = true,
                textStyle = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = Farben.Schullila),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Farben.Schullila, unfocusedBorderColor = Farben.Lavendel),
                modifier = Modifier.fillMaxWidth(),
            )
            Frage(stringResource(R.string.frage_klasse))
            Wahlreihe {
                JAHRGANGSSTUFEN.forEach { s ->
                    val beschreibung = if (s == 0) stringResource(R.string.kita_beschreibung)
                        else stringResource(R.string.klasse_beschreibung, s, jahrgangsname(s))
                    Wahlknopf("$s", jahrgangsname(s), s == stufe, Modifier.weight(1f), beschreibung = beschreibung) { stufe = s }
                }
            }
        }
        Hauptknopf(stringResource(R.string.los), R.drawable.symbol_play_arrow, enabled = bereit) {
            stufe?.let { fertig(Profil.erstellen(name, it, LocalDate.now().toString())) }
        }
    }
}

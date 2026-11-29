package de.rechenmaus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.JAHRGANGSSTUFEN
import de.rechenmaus.kern.MAX_NAMENSLAENGE
import de.rechenmaus.kern.Profil
import de.rechenmaus.kern.bereinigeName
import de.rechenmaus.kern.jahrgangsname
import java.time.LocalDate

private val Gewaehlt = Color(0xFFE76F51)
private val Los = Color(0xFF2A9D8F)

@Composable
fun Anmeldung(fertig: (Profil) -> Unit, modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("") }
    var stufe by remember { mutableStateOf<Int?>(null) }
    val bereit = bereinigeName(name).isNotEmpty() && stufe != null

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("🐭 Hallo!", fontSize = 40.sp)
        Text("✏️ Wie heißt du?", fontSize = 26.sp)
        OutlinedTextField(
            value = name,
            onValueChange = { if (it.length <= MAX_NAMENSLAENGE) name = it },
            singleLine = true,
            textStyle = TextStyle(fontSize = 28.sp, textAlign = TextAlign.Center),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.width(280.dp),
        )
        Text("🎒 In welche Klasse gehst du?", fontSize = 26.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            JAHRGANGSSTUFEN.forEach { s ->
                Button(
                    onClick = { stufe = s },
                    modifier = Modifier.size(width = 88.dp, height = 88.dp),
                    contentPadding = PaddingValues(4.dp),
                    shape = RoundedCornerShape(20.dp),
                    border = if (s == stufe) BorderStroke(4.dp, Color(0xFF3D2C1E)) else null,
                    colors = ButtonDefaults.buttonColors(containerColor = if (s == stufe) Gewaehlt else Kaese),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$s", fontSize = 28.sp)
                        Text(jahrgangsname(s), fontSize = 13.sp, maxLines = 1)
                    }
                }
            }
        }
        Button(
            onClick = { stufe?.let { fertig(Profil.erstellen(name, it, LocalDate.now().toString())) } },
            enabled = bereit,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Los),
        ) {
            Text("Los geht's! ▶️", fontSize = 26.sp, modifier = Modifier.padding(8.dp))
        }
    }
}

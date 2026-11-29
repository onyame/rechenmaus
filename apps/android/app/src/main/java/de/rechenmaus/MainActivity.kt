package de.rechenmaus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.Aufgabe
import de.rechenmaus.kern.Profil
import de.rechenmaus.kern.Rechenart
import de.rechenmaus.kern.Speicher

internal val Kaese = Color(0xFFF4A261)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val speicher = Speicher(getExternalFilesDir(null) ?: filesDir)
        setContent {
            MaterialTheme {
                Scaffold { innen ->
                    var profil by remember { mutableStateOf(speicher.profilLaden()) }
                    val modifier = Modifier.fillMaxSize().padding(innen)
                    when (val p = profil) {
                        null -> Anmeldung(
                            fertig = { neu ->
                                speicher.profilSpeichern(neu)
                                profil = neu
                            },
                            modifier = modifier,
                        )
                        else -> Startseite(p, modifier)
                    }
                }
            }
        }
    }
}

@Composable
fun Startseite(profil: Profil, modifier: Modifier = Modifier) {
    val aufgabe = Aufgabe(3, 4, Rechenart.PLUS)
    var rueckmeldung by remember { mutableStateOf("") }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("🐭 Hallo ${profil.anzeigename}!", fontSize = 32.sp)
        Text("${aufgabe.a} + ${aufgabe.b} = ?", fontSize = 56.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            listOf(6, 7, 8).forEach { antwort ->
                Button(
                    onClick = {
                        rueckmeldung = if (aufgabe.istRichtig(antwort)) "Super! 🧀" else "Versuch es noch mal!"
                    },
                    modifier = Modifier.size(80.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Kaese),
                ) {
                    Text("$antwort", fontSize = 28.sp)
                }
            }
        }
        Text(rueckmeldung, fontSize = 22.sp)
    }
}

@Preview(showBackground = true)
@Composable
private fun StartseitePreview() {
    MaterialTheme { Startseite(Profil.erstellen("Mia", 1, "2026-11-29")) }
}

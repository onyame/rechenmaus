package de.rechenmaus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import de.rechenmaus.kern.Rechenart
import de.rechenmaus.kern.Speicher

internal val Kaese = Color(0xFFF4A261)

private data class Uebung(val rechenart: Rechenart, val zahlenraum: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val speicher = Speicher(getExternalFilesDir(null) ?: filesDir)
        setContent {
            MaterialTheme {
                Scaffold { innen ->
                    var profil by remember { mutableStateOf(speicher.profilLaden()) }
                    var uebung by remember { mutableStateOf<Uebung?>(null) }
                    val modifier = Modifier.fillMaxSize().padding(innen)
                    val p = profil
                    val u = uebung
                    when {
                        p == null -> Anmeldung(
                            fertig = { neu ->
                                speicher.profilSpeichern(neu)
                                profil = neu
                            },
                            modifier = modifier,
                        )
                        u != null -> {
                            BackHandler { uebung = null }
                            Ueben(u.rechenart, u.zahlenraum, zurueck = { uebung = null }, modifier = modifier)
                        }
                        else -> Auswahl(p, los = { r, n -> uebung = Uebung(r, n) }, modifier = modifier)
                    }
                }
            }
        }
    }
}

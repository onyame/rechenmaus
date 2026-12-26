package de.rechenmaus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import de.rechenmaus.kern.Testergebnis
import de.rechenmaus.kern.Speicher

private sealed interface Seite {
    data object Auswahl : Seite
    data class Laeuft(val einstellung: Einstellung) : Seite
    data class Ergebnis(val test: Testergebnis) : Seite
    data object MeineTests : Seite
}

/**
 * Bewahrt die Seite auf, wenn Android die App im Hintergrund beendet. Die Auswertung ist schon
 * gespeichert; nach einem Neustart zeigt die App stattdessen „Meine Tests“.
 */
private val SeitenSpeicher = Saver<Seite, String>(
    save = {
        when (it) {
            Seite.Auswahl -> "auswahl"
            is Seite.Laeuft -> "laeuft:" + it.einstellung.alsText()
            is Seite.Ergebnis, Seite.MeineTests -> "tests"
        }
    },
    restore = {
        when {
            it.startsWith("laeuft:") -> Seite.Laeuft(Einstellung.ausText(it.removePrefix("laeuft:")))
            it == "tests" -> Seite.MeineTests
            else -> Seite.Auswahl
        }
    },
)

private fun seitenSchluessel(seite: Seite): String = when (seite) {
    Seite.Auswahl -> "auswahl"
    is Seite.Laeuft -> "laeuft:" + seite.einstellung.alsText()
    is Seite.Ergebnis -> "ergebnis:" + seite.test.beginn
    Seite.MeineTests -> "tests"
}

private val EinstellungsSpeicher = Saver<Einstellung?, String>(
    save = { it?.alsText() ?: "" },
    restore = { if (it.isEmpty()) null else Einstellung.ausText(it) },
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Symbole in Status- und Navigationsleiste passen zum Systemmodus (hell oder dunkel)
        val hell = Color(0xFFFFF8EC).toArgb()
        val dunkel = Color(0xFF1B1433).toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(hell, dunkel),
            navigationBarStyle = SystemBarStyle.auto(hell, dunkel),
        )
        val speicher = Speicher(getExternalFilesDir(null) ?: filesDir)
        setContent {
            RechenmausTheme {
                Scaffold(containerColor = Farben.Hintergrund) { innen ->
                    var profil by remember { mutableStateOf(speicher.profilLaden()) }
                    var seite by rememberSaveable(stateSaver = SeitenSpeicher) { mutableStateOf<Seite>(Seite.Auswahl) }
                    var letzte by rememberSaveable(stateSaver = EinstellungsSpeicher) { mutableStateOf<Einstellung?>(null) }
                    val zurAuswahl = { seite = Seite.Auswahl }
                    val modifier = Modifier.fillMaxSize().padding(innen)
                    val p = profil
                    if (p == null) {
                        Anmeldung(
                            fertig = { neu ->
                                speicher.profilSpeichern(neu)
                                profil = neu
                            },
                            modifier = modifier,
                        )
                        return@Scaffold
                    }
                    if (seite != Seite.Auswahl) BackHandler(onBack = zurAuswahl)
                    // Seitenwechsel weich überblenden (bei „Animationen entfernen“ sofort)
                    AnimatedContent(
                        targetState = seite,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 10 }) togetherWith fadeOut(tween(120))
                        },
                        // Stabiler Text-Schlüssel: Aufzählungswerte haben in jedem Prozess andere Hashwerte,
                        // sonst passt der aufbewahrte Zustand nach dem Beenden der App nicht mehr zur Seite.
                        contentKey = { seitenSchluessel(it) },
                        label = "Seitenwechsel",
                    ) { s ->
                        when (s) {
                            Seite.Auswahl -> Auswahl(
                                p,
                                letzte,
                                los = {
                                    letzte = it
                                    seite = Seite.Laeuft(it)
                                },
                                meineTests = { seite = Seite.MeineTests },
                                modifier = modifier,
                            )
                            is Seite.Laeuft -> {
                                val e = s.einstellung
                                if (e.modus == Modus.UEBEN) {
                                    Ueben(e.rechenarten, e.zahlenraum, e.antwortart, zurueck = zurAuswahl, modifier = modifier)
                                } else {
                                    Testlauf(
                                        p, e.rechenarten, e.zahlenraum, e.antwortart, e.anzahl, e.minuten,
                                        fertig = { test ->
                                            speicher.testSpeichern(test)
                                            seite = Seite.Ergebnis(test)
                                        },
                                        abbrechen = zurAuswahl,
                                        modifier = modifier,
                                    )
                                }
                            }
                            is Seite.Ergebnis -> Auswertung(s.test, fertig = zurAuswahl, modifier = modifier)
                            Seite.MeineTests -> Testuebersicht(p, speicher, zurueck = zurAuswahl, modifier = modifier)
                        }
                    }
                }
            }
        }
    }
}

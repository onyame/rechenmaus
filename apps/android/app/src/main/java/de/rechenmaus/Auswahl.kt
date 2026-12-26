package de.rechenmaus

import net.andreas_schreiber.rechenmaus.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.ANZAHLEN
import de.rechenmaus.kern.Antwortart
import de.rechenmaus.kern.Profil
import de.rechenmaus.kern.Rechenart
import de.rechenmaus.kern.ZAHLENRAEUME
import de.rechenmaus.kern.ZEITEN_MINUTEN
import de.rechenmaus.kern.sortiereRechenarten
import de.rechenmaus.kern.zahlenraumFuer

enum class Modus { UEBEN, TEST }

data class Einstellung(
    val modus: Modus,
    val rechenarten: List<Rechenart>,
    val zahlenraum: Int,
    val antwortart: Antwortart,
    val anzahl: Int,
    val minuten: Int,
) {
    /** Textform zum Aufbewahren, z. B. `TEST;plus,minus;100;eingabe;10;5` */
    fun alsText(): String = listOf(modus.name, rechenarten.joinToString(",") { it.id }, zahlenraum, antwortart.id, anzahl, minuten).joinToString(";")

    companion object {
        fun ausText(text: String): Einstellung {
            val t = text.split(";")
            return Einstellung(
                Modus.valueOf(t[0]),
                t[1].split(",").map { Rechenart.ausId(it) },
                t[2].toInt(),
                Antwortart.entries.first { it.id == t[3] },
                t[4].toInt(),
                t[5].toInt(),
            )
        }
    }
}

@Composable
fun Auswahl(
    profil: Profil,
    /** zuletzt gewählte Einstellung; beim ersten Mal Vorauswahl nach Jahrgang */
    letzte: Einstellung?,
    los: (Einstellung) -> Unit,
    meineTests: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var modus by remember { mutableStateOf(letzte?.modus ?: Modus.UEBEN) }
    var rechenarten by remember { mutableStateOf(letzte?.rechenarten ?: listOf(Rechenart.PLUS)) }
    var zahlenraum by remember { mutableIntStateOf(letzte?.zahlenraum ?: zahlenraumFuer(profil.jahrgangsstufe)) }
    var antwortart by remember { mutableStateOf(letzte?.antwortart ?: Antwortart.AUSWAHL) }
    var anzahl by remember { mutableIntStateOf(letzte?.anzahl ?: 10) }
    var minuten by remember { mutableIntStateOf(letzte?.minuten ?: 5) }

    val rechnenKarte: @Composable (Modifier) -> Unit = { karteModifier ->
        Karte(karteModifier) {
            Frage(stringResource(R.string.frage_rechnen))
            Text(stringResource(R.string.hinweis_mehrere), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Farben.Lavendel)
            Wahlreihe {
                Rechenart.entries.forEach { r ->
                    Wahlknopf(r.zeichen, r.anzeigename(), r in rechenarten, Modifier.weight(1f), beschreibung = r.anzeigename(), mehrfach = true) {
                        // Mehrfachauswahl: an- und abwählen, mindestens eine Rechenart bleibt gewählt
                        rechenarten = when {
                            r !in rechenarten -> sortiereRechenarten(rechenarten + r)
                            rechenarten.size > 1 -> rechenarten - r
                            else -> rechenarten
                        }
                    }
                }
            }
            Frage(stringResource(R.string.frage_zahlenraum))
            Wahlreihe {
                ZAHLENRAEUME.forEach { n -> Wahlknopf("$n", stringResource(R.string.bis), n == zahlenraum, Modifier.weight(1f), beschreibung = stringResource(R.string.bis_zahl, n)) { zahlenraum = n } }
            }
            Frage(stringResource(R.string.frage_antworten))
            Wahlreihe {
                Wahlknopf("", stringResource(R.string.antwort_auswaehlen), antwortart == Antwortart.AUSWAHL, Modifier.width(96.dp), beschreibung = stringResource(R.string.antwort_auswaehlen), symbol = R.drawable.symbol_touch_app) { antwortart = Antwortart.AUSWAHL }
                Wahlknopf("", stringResource(R.string.antwort_eintippen), antwortart == Antwortart.EINGABE, Modifier.width(96.dp), beschreibung = stringResource(R.string.antwort_eintippen), symbol = R.drawable.symbol_dialpad) { antwortart = Antwortart.EINGABE }
            }
        }
    }

    val testKarte: @Composable (Modifier) -> Unit = { karteModifier ->
        Karte(karteModifier) {
            Frage(stringResource(R.string.frage_anzahl))
            Wahlreihe {
                ANZAHLEN.forEach { n -> Wahlknopf("$n", stringResource(R.string.aufgaben_kurz), n == anzahl, Modifier.weight(1f), beschreibung = pluralStringResource(R.plurals.anzahl_aufgaben, n, n)) { anzahl = n } }
            }
            Frage(stringResource(R.string.frage_zeit))
            Wahlreihe {
                ZEITEN_MINUTEN.forEach { m -> Wahlknopf("$m", stringResource(R.string.minuten_kurz), m == minuten, Modifier.weight(1f), beschreibung = pluralStringResource(R.plurals.anzahl_minuten, m, m)) { minuten = m } }
            }
        }
    }

    BoxWithConstraints(modifier) {
        // Tablet im Testmodus: Rechnen- und Test-Karte nebeneinander
        val nebeneinander = maxWidth >= 720.dp && modus == Modus.TEST
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Kopf(stringResource(R.string.hallo_name, profil.anzeigename))
            Wahlreihe {
                Wahlknopf("", stringResource(R.string.modus_ueben), modus == Modus.UEBEN, Modifier.width(96.dp), beschreibung = stringResource(R.string.modus_ueben), symbol = R.drawable.symbol_fitness_center) { modus = Modus.UEBEN }
                Wahlknopf("", stringResource(R.string.modus_test), modus == Modus.TEST, Modifier.width(96.dp), beschreibung = stringResource(R.string.modus_test), symbol = R.drawable.symbol_edit_note) { modus = Modus.TEST }
            }
            if (nebeneinander) {
                Row(Modifier.widthIn(max = 1060.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    rechnenKarte(Modifier.weight(1f))
                    testKarte(Modifier.weight(1f))
                }
            } else {
                rechnenKarte(Modifier)
                if (modus == Modus.TEST) testKarte(Modifier)
            }
            Hauptknopf(stringResource(R.string.los), R.drawable.symbol_play_arrow) { los(Einstellung(modus, rechenarten, zahlenraum, antwortart, anzahl, minuten)) }
            Nebenknopf(stringResource(R.string.meine_tests), meineTests)
        }
    }
}

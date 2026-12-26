package de.rechenmaus

import net.andreas_schreiber.rechenmaus.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.rechenmaus.kern.Aufgabe

/**
 * Farben aus shared/design/farben.json. Der dunkle Modus nutzt die Werte unter „dunkel“ und
 * wird in [RechenmausTheme] aus der Systemeinstellung übernommen.
 */
object Farben {
    /** Dunkler Modus an oder aus; setzt RechenmausTheme. Als Compose-Zustand, damit die Bausteine beim Wechsel neu zeichnen. */
    var dunkel: Boolean by mutableStateOf(false)

    /** Schrift und Linien auf hellen Flächen. */
    val Schullila: Color get() = if (dunkel) Color(0xFFCDBFFF) else Color(0xFF332565)
    /** Flächen mit weißer Schrift (gewählte Knöpfe, Hauptknopf, Kopfzeile). */
    val Fuellung: Color get() = if (dunkel) Color(0xFF5B4AA8) else Color(0xFF332565)
    val SchullilaDunkel: Color get() = if (dunkel) Color(0xFF0E0A1F) else Color(0xFF1F1640)
    val Lavendel: Color get() = if (dunkel) Color(0xFFA99CE0) else Color(0xFF6A5BB0)
    val LavendelHell: Color get() = if (dunkel) Color(0xFF3A2E60) else Color(0xFFECE8F7)
    val Kaese: Color = Color(0xFFFFC233)
    val KaeseDunkel: Color = Color(0xFFD99A00)
    /** Schrift auf Käse-Gelb. */
    val AufKaese: Color get() = if (dunkel) Color(0xFF1B1433) else Color(0xFF332565)
    val Hintergrund: Color get() = if (dunkel) Color(0xFF1B1433) else Color(0xFFFFF8EC)
    val Karte: Color get() = if (dunkel) Color(0xFF2A2048) else Color(0xFFFFFFFF)
    val Text: Color get() = if (dunkel) Color(0xFFF2EEFF) else Color(0xFF2A2140)
    val Richtig: Color get() = if (dunkel) Color(0xFF5FD08E) else Color(0xFF1A7A43)
    val RichtigDunkel: Color get() = if (dunkel) Color(0xFF1F5C38) else Color(0xFF0F4D29)
    val Falsch: Color get() = if (dunkel) Color(0xFFFF8A8F) else Color(0xFFC42F36)
    val Offen: Color get() = if (dunkel) Color(0xFFFFB347) else Color(0xFFA85607)
    /** Haken auf Grün. */
    val AufRichtig: Color get() = if (dunkel) Color(0xFF1B1433) else Color(0xFFFFFFFF)
}

private val EckenKnopf = RoundedCornerShape(20.dp)
private val EckenKarte = RoundedCornerShape(28.dp)

/**
 * Schriftrollen der App. Größen stehen nur hier; Bausteine nutzen `MaterialTheme.typography`.
 * Die Farbe setzt jeder Aufruf selbst, damit Überschriften auf Lila und auf Weiß passen.
 */
private val Schriften = Typography(
    headlineLarge = TextStyle(fontSize = 36.sp, fontWeight = FontWeight.ExtraBold),   // „Hallo!“
    headlineMedium = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.ExtraBold),  // „Meine Tests“
    headlineSmall = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.ExtraBold),   // Kopfzeile, Ergebnis
    titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),           // Fragen über Knopfreihen
    titleMedium = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold),          // Erklärungssatz
)

@Composable
fun RechenmausTheme(content: @Composable () -> Unit) {
    // Dunkler Modus folgt der Systemeinstellung; beim Wechsel startet Android die Aktivität neu
    Farben.dunkel = isSystemInDarkTheme()
    val schema = if (Farben.dunkel) {
        darkColorScheme(
            primary = Farben.Fuellung,
            onPrimary = Color.White,
            secondary = Farben.Kaese,
            onSecondary = Farben.AufKaese,
            background = Farben.Hintergrund,
            onBackground = Farben.Text,
            surface = Farben.Karte,
            onSurface = Farben.Text,
            error = Farben.Falsch,
        )
    } else {
        lightColorScheme(
            primary = Farben.Fuellung,
            onPrimary = Color.White,
            secondary = Farben.Kaese,
            onSecondary = Farben.AufKaese,
            background = Farben.Hintergrund,
            onBackground = Farben.Text,
            surface = Farben.Karte,
            onSurface = Farben.Text,
            error = Farben.Falsch,
        )
    }
    MaterialTheme(colorScheme = schema, typography = Schriften, content = content)
}

/** Fläche mit farbigem „Sockel“ darunter, damit Knöpfe wie zum Drücken aussehen. */
@Composable
private fun MitSockel(sockel: Color, hoehe: Dp, modifier: Modifier = Modifier, inhalt: @Composable () -> Unit) {
    Box(modifier.background(sockel, EckenKnopf).padding(bottom = hoehe)) { inhalt() }
}

/**
 * Text in einer Zeile, der bei großer Systemschrift kleiner wird statt abgeschnitten zu werden
 * (für Zahlen in Knöpfen mit fester Größe).
 */
@Composable
fun PassenderText(text: String, groesste: TextUnit, farbe: Color, gewicht: FontWeight = FontWeight.ExtraBold, kleinste: TextUnit = 10.sp) {
    BasicText(
        text,
        style = TextStyle(color = farbe, fontWeight = gewicht, textAlign = TextAlign.Center),
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = kleinste, maxFontSize = groesste),
    )
}

/**
 * Auswahlknopf mit großer Hauptzeile und kleiner Beschriftung. Gewählt: lila mit gelbem Ring.
 * `symbol` ersetzt die Hauptzeile durch ein Material-Symbol (dann ist `oben` leer).
 * `beschreibung` liest TalkBack vor (statt „oben unten“). `mehrfach`: Ankreuzfeld statt Optionsfeld.
 */
@Composable
fun Wahlknopf(
    oben: String,
    unten: String,
    gewaehlt: Boolean,
    modifier: Modifier = Modifier,
    beschreibung: String = "$oben $unten",
    mehrfach: Boolean = false,
    symbol: Int? = null,
    onClick: () -> Unit,
) {
    val ring = if (gewaehlt) Modifier.background(Farben.Kaese, RoundedCornerShape(24.dp)).padding(3.dp) else Modifier.padding(3.dp)
    Box(modifier.then(ring)) {
        MitSockel(if (gewaehlt) Farben.SchullilaDunkel else Farben.LavendelHell, 4.dp) {
            Surface(
                onClick = onClick,
                shape = EckenKnopf,
                color = if (gewaehlt) Farben.Fuellung else Farben.Karte,
                contentColor = if (gewaehlt) Color.White else Farben.Schullila,
                border = BorderStroke(3.dp, if (gewaehlt) Farben.Fuellung else Farben.Lavendel),
                modifier = Modifier.fillMaxWidth().height(76.dp).semantics {
                    contentDescription = beschreibung
                    if (mehrfach) {
                        role = Role.Checkbox
                        toggleableState = ToggleableState(gewaehlt)
                    } else {
                        role = Role.RadioButton
                        selected = gewaehlt
                    }
                },
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp).clearAndSetSemantics {},
                ) {
                    val farbe = if (gewaehlt) Color.White else Farben.Schullila
                    if (symbol != null) {
                        Icon(painterResource(symbol), contentDescription = null, tint = farbe, modifier = Modifier.size(36.dp))
                    } else {
                        PassenderText(oben, if (oben.length > 3) 22.sp else 28.sp, farbe)
                    }
                    PassenderText(unten, 12.sp, farbe, FontWeight.Bold, kleinste = 8.sp)
                }
            }
        }
    }
}

/** Reihe aus bis zu vier gleich breiten Wahlknöpfen. */
@Composable
fun Wahlreihe(inhalt: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        content = inhalt,
    )
}

/** Gelber Antwortknopf mit großer Zahl. */
@Composable
fun Antwortknopf(antwort: Int, onClick: () -> Unit) {
    MitSockel(Farben.KaeseDunkel, 6.dp) {
        Surface(
            onClick = onClick,
            shape = EckenKnopf,
            color = Farben.Kaese,
            contentColor = Farben.AufKaese,
            modifier = Modifier.size(width = 100.dp, height = 88.dp),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                PassenderText("$antwort", if (antwort >= 1000) 26.sp else 34.sp, Farben.AufKaese)
            }
        }
    }
}

/** Lila Hauptknopf, z. B. „Los geht's!“, optional mit Symbol dahinter. */
@Composable
fun Hauptknopf(text: String, symbol: Int? = null, enabled: Boolean = true, onClick: () -> Unit) {
    Box(Modifier.background(if (enabled) Farben.SchullilaDunkel else Color.Transparent, CircleShape).padding(bottom = 6.dp)) {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Farben.Fuellung, disabledContainerColor = Farben.Fuellung.copy(alpha = 0.35f), disabledContentColor = Color.White),
        ) {
            Text(text, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            if (symbol != null) {
                Icon(painterResource(symbol), contentDescription = null, modifier = Modifier.padding(start = 8.dp).size(28.dp))
            }
        }
    }
}

@Composable
fun Nebenknopf(text: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, shape = CircleShape, border = BorderStroke(3.dp, Farben.Schullila)) {
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Farben.Schullila)
    }
}

/**
 * Material-Top-App-Bar für Unterseiten: Titel, Zurück-Pfeil links, Aktionen rechts.
 * Die Seite liegt schon im Innenabstand des Scaffold, deshalb keine eigenen Systemleisten-Abstände.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Leiste(
    titel: String,
    zurueck: (() -> Unit)?,
    zurueckBeschreibung: String = "",
    aktionen: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = {
            Text(titel, style = MaterialTheme.typography.titleLarge, color = Farben.Schullila, modifier = Modifier.semantics { heading() })
        },
        navigationIcon = {
            if (zurueck != null) {
                IconButton(onClick = zurueck) {
                    Icon(painterResource(R.drawable.symbol_arrow_back), contentDescription = zurueckBeschreibung, tint = Farben.Schullila, modifier = Modifier.size(30.dp))
                }
            }
        },
        actions = {
            Row(Modifier.padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) { aktionen() }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Farben.Hintergrund,
            scrolledContainerColor = Farben.Hintergrund,
            titleContentColor = Farben.Schullila,
            navigationIconContentColor = Farben.Schullila,
            actionIconContentColor = Farben.Schullila,
        ),
        windowInsets = WindowInsets(0),
    )
}

/** Lila Kapsel für Zähler und Uhr, optional mit Symbol davor. */
@Composable
fun Pille(text: String, farbe: Color = Farben.Fuellung, symbol: Int? = null, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.clip(CircleShape).background(farbe).padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (symbol != null) Icon(painterResource(symbol), contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        Text(text, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/** Symbol mit farbigem Text, z. B. für „4 richtig“. */
@Composable
fun SymbolText(symbol: Int, text: String, farbe: Color, groesse: Dp = 20.dp) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(painterResource(symbol), contentDescription = null, tint = farbe, modifier = Modifier.size(groesse))
        Text(text, color = farbe, fontWeight = FontWeight.Bold)
    }
}

/**
 * Seite mit Aufgabe und Antworten. Hochkant untereinander; bei wenig Höhe (Querformat)
 * zweispaltig: links Kopfzeile, Aufgabe und Rückmeldung, rechts die Antworten.
 * `antworten` bekommt `kompakt = true`, wenn wenig Höhe da ist.
 */
@Composable
fun Aufgabenseite(
    kopfzeile: @Composable RowScope.() -> Unit,
    aufgabe: @Composable () -> Unit,
    antworten: @Composable (kompakt: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    unten: @Composable () -> Unit = {},
) {
    BoxWithConstraints(modifier) {
        val querformat = maxWidth > maxHeight && maxHeight < 600.dp
        val kompakt = maxHeight < 600.dp
        if (querformat) {
            Row(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, content = kopfzeile)
                    Column(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        aufgabe()
                        unten()
                    }
                }
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) { antworten(true) }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, content = kopfzeile)
                Column(
                    Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(if (kompakt) 12.dp else 20.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    aufgabe()
                    antworten(kompakt)
                    unten()
                }
            }
        }
    }
}

/** Weiße Karte mit runden Ecken. */
@Composable
fun Karte(modifier: Modifier = Modifier, inhalt: @Composable ColumnScope.() -> Unit) {
    Surface(shape = EckenKarte, color = Farben.Karte, shadowElevation = 3.dp, modifier = modifier.widthIn(max = 520.dp).fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = inhalt,
        )
    }
}

/** Frage über einer Knopfreihe. TalkBack liest sie ohne das Schmuck-Emoji am Anfang vor. */
@Composable
fun Frage(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        color = Farben.Schullila,
        textAlign = TextAlign.Center,
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = ohneSchmuck(text)
            heading()
        },
    )
}

/** Entfernt Emojis und Zeichen vor dem ersten Buchstaben, z. B. „🧮 Was …“ → „Was …“. */
fun ohneSchmuck(text: String): String = text.dropWhile { !it.isLetterOrDigit() }

/** Lila Kopfleiste mit weißem Schullogo und Begrüßung. */
@Composable
fun Kopf(text: String) {
    MitSockel(Farben.SchullilaDunkel, 6.dp, Modifier.widthIn(max = 520.dp).fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Farben.Fuellung, EckenKnopf).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Image(painterResource(R.drawable.kgs_logo_weiss), contentDescription = stringResource(R.string.logo_beschreibung), modifier = Modifier.size(64.dp))
            Text(text, color = Color.White, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
        }
    }
}

/**
 * Großes lila Schullogo für die Anmeldung. Im dunklen Modus wird es in Hell eingefärbt,
 * sonst ist es auf dunklem Papier nicht zu sehen.
 */
@Composable
fun GrossesLogo() {
    Image(
        painterResource(R.drawable.kgs_logo_lila),
        contentDescription = stringResource(R.string.logo_beschreibung),
        modifier = Modifier.size(180.dp),
        colorFilter = if (Farben.dunkel) ColorFilter.tint(Farben.Schullila) else null,
    )
}

/** Große lila Aufgabe, z. B. „3 + 4 = ?“; passt sich der Breite an. TalkBack liest sie ausgesprochen vor. */
@Composable
fun Aufgabentext(aufgabe: Aufgabe) {
    val vorgelesen = vorlesen(aufgabe)
    Box(Modifier.clearAndSetSemantics { contentDescription = vorgelesen }) {
        PassenderText(aufgabe.text, 56.sp, Farben.Schullila, FontWeight.Black, kleinste = 24.sp)
    }
}

---
title: Rechenmaus – Vorschläge für Android-Design
created: 2026-12-04
updated: 2026-12-05
tags:
  - projekt/rechenmaus
  - design
  - android
---

# Vorschläge: Android-Design-Richtlinien

Abgleich der Android-App von [[README|Rechenmaus]] mit den Richtlinien unter [developer.android.com/design](https://developer.android.com/design). Bisheriges Design in [[Design]], Fortschritt in [[Dokumentation]].

> [!info] Quellen
> Gelesen: Design-Startseite, [Adaptive Apps](https://developer.android.com/develop/adaptive-apps), [Barrierefreiheit](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility). Für Predictive Back, Edge-to-Edge, Farbe, Themes, Icons und Material 3 sind die Vorschläge aus der Index-Übersicht und allgemeinem Android-Wissen abgeleitet; die Einzelseiten wurden nicht gelesen.

> [!note] Kindgerechtes Design bleibt
> Schulfarben, große Knöpfe mit Sockel und das Käse-Gelb weichen bewusst von Standard-Material ab. Die Vorschläge zielen darauf, die Technik und das Verhalten Android-konform zu machen, nicht das Aussehen zu vereinheitlichen.

## Hohe Priorität

### 1. Querformat und große Bildschirme (adaptive Layouts) ✅

> [!tip] Umgesetzt in Schritt 17
> Siehe [[Dokumentation]].

- **Problem:** Die App lässt sich drehen. Im Querformat hat das Moto nur etwa 390 dp Höhe. Die Übungsseite mit Zahlenfeld braucht etwa 550 dp (Kopfzeile 56, Aufgabe 70, Anzeige 60, vier Tastenreihen 300, Abstände). Unten wird abgeschnitten, und es lässt sich nicht scrollen.
- **Vorschlag:** Window Size Classes nutzen. Bei geringer Höhe oder im Querformat zweispaltig: links Aufgabe und Rückmeldung, rechts Antworten bzw. Zahlenfeld. Auf Tablets die Auswahlseite zweispaltig (Rechenart und Zahlenraum links, Test-Einstellungen rechts).
- **Prüfen:** mit dem Emulator in veränderbarer Größe und auf dem Moto im Querformat.

### 2. App-Symbol ✅

> [!tip] Umgesetzt in Schritt 17
> Siehe [[Dokumentation]].

- **Problem:** Die App hat kein eigenes Symbol, der Startbildschirm zeigt das Android-Standardsymbol.
- **Vorschlag:** Adaptives Symbol mit Vordergrund (Maus oder „+“ in Weiß/Gelb), Hintergrund in Schul-Lila und einer **einfarbigen Fassung** für themenfarbige Symbole ab Android 13.

### 3. Symbole statt Emojis für Bedienelemente ✅

> [!tip] Umgesetzt in Schritt 17
> Zurück, Löschen, Fertig, Los, Uhr, richtig, falsch, offen. Emojis bleiben als Schmuck (🐭, 🧀, 🎉) und bei den bunten Wahlknöpfen (🏋️, 📝, 👆, 🔢).

- **Problem:** Emojis sehen je nach Android-Version unterschiedlich aus. Auf Android 9 war ✅ nur ein blasser grauer Haken. ⬅️ und ⌫ sind als Emoji klein und uneinheitlich.
- **Vorschlag:** Für Bedienelemente Material Symbols nutzen (Zurück-Pfeil `ArrowBack` gespiegelt für Rechts-nach-links, Löschen `Backspace`, Fertig `Check`, Richtig/Falsch `CheckCircle`/`Cancel`, Uhr `Timer`). Emojis nur als Schmuck (🐭, 🧀) und dann ohne Bedeutung für die Bedienung.

### 4. Barrierefreiheit ✅

> [!tip] Umgesetzt in Schritt 18
> Siehe [[Dokumentation]]. Ein Durchlauf mit eingeschaltetem TalkBack und dem Accessibility Scanner steht noch aus.

- **Mehrfachauswahl richtig auszeichnen:** Die Rechenart-Knöpfe sind als `RadioButton` ausgezeichnet, sind aber an- und abwählbar. Besser `toggleable` mit Rolle `Checkbox`. TalkBack sagt dann „angekreuzt / nicht angekreuzt“.
- **Uhr ansagen:** Die Restzeit als Live-Region nur in sinnvollen Abständen ansagen (z. B. „noch 1 Minute“, „noch 10 Sekunden“), nicht jede Sekunde.
- **Schriftgröße:** Antwortknöpfe und Tasten haben feste Größen (100 × 88 dp, 84 × 62 dp). Bei Systemschrift 200 % könnten Zahlen abgeschnitten werden. Mit großer Schrift prüfen; Größen mit `heightIn(min = …)` statt fester Höhe.
- **Beschreibungen:** Das große Logo hat eine Beschreibung. Dekorative Emojis (🧀-Reihe) für TalkBack ausblenden oder zusammenfassen („4 Käsestücke“).
- **Prüfen:** mit TalkBack und dem Accessibility Scanner.

### 5. Zurück-Navigation und Zustand ✅

> [!tip] Umgesetzt in Schritt 18
> Siehe [[Dokumentation]]. Die Vorschau der Zurück-Geste lässt sich erst ab Android 13 sehen, nicht auf dem Moto (Android 9).

- **Predictive Back:** `android:enableOnBackInvokedCallback="true"` im Manifest setzen, damit die Zurück-Geste die Vorschau zeigt. Im Test vor dem Abbrechen nachfragen („Test wirklich abbrechen?“), weil sonst eine versehentliche Wischgeste den Test verwirft.
- **Zustand sichern:** Bisher verhindert `configChanges` das Neustarten beim Drehen. Robuster sind `rememberSaveable` bzw. ein `ViewModel` mit `SavedStateHandle`. Dann übersteht ein laufender Test auch, wenn Android die App im Hintergrund beendet.

## Mittlere Priorität

### 6. Material-3-Theme vollständig nutzen

- **Farbrollen:** Aus Schul-Lila als Ausgangsfarbe mit dem Material Theme Builder alle Rollen erzeugen (`primaryContainer`, `surfaceContainer`, `outline` …) und die Bausteine darauf umstellen, statt fester Farben.
- **Schrift:** Eine eigene `Typography` mit abgerundeter Schrift (z. B. Nunito oder Fredoka, über Downloadable Fonts oder eingebunden) und die Rollen nutzen: `displayLarge` für die Aufgabe, `headlineMedium` für Überschriften, `titleMedium` für Fragen. Bisher stehen feste `sp`-Werte in jeder Datei.
- **Formen:** `MaterialTheme.shapes` mit 20 dp (Knöpfe) und 28 dp (Karten) festlegen.
- **Dunkles Design:** Ein dunkles Farbschema für den Abend. Für Kinder optional; mindestens die Anzeige prüfen, wenn das System dunkel eingestellt ist.
- **Dynamische Farben** (Farben aus dem Hintergrundbild) bewusst **nicht** nutzen, weil die Schulfarben zur Marke gehören.

### 7. Startbildschirm (Splash Screen) ✅

> [!tip] Umgesetzt in Schritt 19
> Siehe [[Dokumentation]].

- Ab Android 12 zeigt das System beim Start automatisch einen Startbildschirm. Mit der SplashScreen-API (`core-splashscreen`) Schul-Lila als Hintergrund und das App-Symbol festlegen, auch für Android 9 (Moto) einheitlich.
- Das Fenster-Theme im Manifest (`Theme.Material.Light.NoActionBar`) auf ein eigenes Theme mit dem Papier-Hintergrund umstellen, damit beim Start kein weißes Aufblitzen entsteht.

### 8. Bewegung und Haptik ✅

> [!tip] Umgesetzt in Schritt 19
> Vibration folgt der Systemeinstellung; eine eigene Einstellung in der App gibt es noch nicht.

- Übergänge zwischen den Seiten mit `AnimatedContent` (kurzes Gleiten oder Überblenden).
- Kurzes Vibrieren bei richtig/falsch über `HapticFeedback`, sparsam und abschaltbar.
- Kleine Belohnungsanimation bei „Super! 🧀“ (Käse springt in den Zähler).

### 9. Texte in Ressourcen ✅

> [!tip] Umgesetzt in Schritt 19
> Siehe [[Dokumentation]].

- Alle Texte stehen fest im Kotlin-Code. In `strings.xml` verschieben: Voraussetzung für Übersetzungen und für die App-Sprache pro App ab Android 13. Mehrzahl über `plurals` („1 Aufgabe“, „5 Aufgaben“).

## Niedrige Priorität

### 10. Navigation Compose

- Die Seiten werden heute über einen eigenen `when`-Zustand gewechselt. Navigation Compose mit typsicheren Routen bringt Zurück-Stapel, Predictive Back und gesicherten Zustand mit.

### 11. Eingabefeld für den Namen

- Tastatur-Aktion „Fertig“ (`ImeAction.Done`) schließt die Tastatur. Automatisches Ausfüllen für das Feld abschalten.

### 12. Widget (später)

- Ein kleines Startbildschirm-Widget „Heute schon gerechnet? 🧀 12“ passt zur Richtlinie für Widgets und motiviert Kinder.

## Außerhalb der Design-Richtlinien, aber wichtig für Kinder-Apps

> [!important] Google Play: Familien-Richtlinien
> Eine App für Kinder muss im Play Store die Richtlinien für Familien erfüllen (Zielgruppe, Datenschutzerklärung, keine unpassende Werbung, Umgang mit Daten). Vor einer Veröffentlichung prüfen.

## Vorgeschlagene Reihenfolge

1. Querformat und Tablet-Layout (1)
2. App-Symbol und Startbildschirm (2, 7)
3. Material Symbols statt Emojis bei Bedienelementen (3)
4. Barrierefreiheit (4)
5. Predictive Back mit Rückfrage im Test, Zustand sichern (5)
6. Theme mit Farbrollen, Schrift und Formen (6)
7. Texte in Ressourcen (9)
8. Bewegung und Haptik (8)

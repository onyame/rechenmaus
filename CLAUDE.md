# CLAUDE.md – Rechenmaus

Rechenmaus ist eine Mathe-App für die Grundschule. Sie beginnt mit der 1. Klasse.
Jahrgänge wie an der KGS Mainzer Straße: 1 Ersti, 2 Zweiti, 3 Dritti, 4 Vierti.
Plattformen: Web (Desktop und mobil), Android, iOS (iPhone und iPad) und watchOS.

## Projektstruktur

- `apps/web/`: Web-App
- `apps/android/`: Android-App
- `apps/apple/`: iOS- und watchOS-App
- `shared/inhalte/`: Aufgaben und Lernziele, die alle Plattformen gemeinsam nutzen
- `shared/design/`: Farben, Maskottchen, Icons
- `werkzeuge/`: Hilfsskripte für Prüfungen von Hand (z. B. `android_geraet.py` für ein per USB verbundenes Gerät)
- `docs/`: Konzepte, u. a. `docs/Technologie.md`, `docs/Datenspeicherung.md`, `docs/Aufgaben.md` (Regeln für Aufgaben), `docs/Design.md` (Farben, Bausteine, Logo) und `docs/User-Stories.md`
- `Dokumentation.md`: laufendes Arbeitsprotokoll

## Technologie

Android und Apple werden nativ entwickelt, ohne gemeinsame Codebasis. Details in `docs/Technologie.md`.

- Web: TypeScript, React, Vite, PWA
- Android: Kotlin, Jetpack Compose, Material 3, Gradle (Kotlin DSL)
- Apple: Swift 6, SwiftUI. Ein Xcode-Projekt mit iOS- und watchOS-App und dem gemeinsamen Swift Package `RechenmausKern`
- Gemeinsame Inhalte als JSON in `shared/inhalte/`. Jede Plattform prüft ihre Logik mit den Testfällen aus `shared/inhalte/testfaelle/`.

## Daten

- Alle Daten lokal als Markdown-Dateien im Obsidian-Format speichern (YAML-Frontmatter, Wikilinks). Keine Datenbank, kein Server. Format in `docs/Datenspeicherung.md`.
- Die Frontmatter ist die Datenquelle, der Text darunter wird für Menschen erzeugt.
- Eine Datei pro Test bzw. Übungseinheit und Gerät (`Kinder/<id>/Einheiten/<JJJJ-MM-TT-hhmmss>-<plattform>.md`), nach dem Speichern nicht mehr ändern. Pfade nur mit ASCII.
- Testformat 2 mit `rechenarten: [...]` und `antwortart: auswahl|eingabe` (fehlt sie, gilt `auswahl`); Format 1 (`rechenart:`) muss lesbar bleiben. `shared/inhalte/testfaelle/test.json` mit `erzeuge_test.py` neu erzeugen, nicht von Hand ändern.
- Neue Dateiformate zuerst als gemeinsame Testfälle in `shared/inhalte/testfaelle/` festlegen, dann auf allen Plattformen dagegen testen.
- Später: Synchronisation zwischen den Plattformen und ein Obsidian-Vault als Dashboard für Eltern, Lehrkräfte und Kinder.

## Design

- Farben nur aus `shared/design/farben.json` (Schul-Lila `#332565`, Käse-Gelb, Signalfarben). Je Plattform: `index.css` (CSS-Variablen), `Design.kt` (`Farben`), `Design.swift` (`Farben`).
- Bausteine wiederverwenden: Wahlknopf, Antwortknopf, Hauptknopf, Nebenknopf, Pille, Karte, Kopf; Android zusätzlich `Aufgabenseite` (hochkant/quer), `SymbolText` und `Leiste`.
- Android: Immer die Android Style Guidelines (Material Design 3 und Android-Bedienmuster) einhalten, also Material-Komponenten und Systemverhalten nutzen, wo sie passen. Abweichungen nur mit Begründung in `docs/Design.md` oder `Dokumentation.md`.
- Android-Bedienelemente mit Material Symbols (`res/drawable/symbol_*.xml`), keine Emojis. Emojis nur als Schmuck.
- Compose: Breitengrenzen als `widthIn(max = …).fillMaxWidth()`, nicht umgekehrt.
- Android-Barrierefreiheit: `Wahlknopf` immer mit `beschreibung`; Mehrfachauswahl mit `mehrfach = true` (Ankreuzfeld). Zahlen in Knöpfen fester Größe mit `PassenderText`.
- Android-Texte nur aus `res/values/strings.xml` (`stringResource`, `pluralStringResource`, Helfer in `Texte.kt`). Texte in gespeicherten Dateien kommen aus dem Kern.
- Android-TalkBack: Elemente mit Text und eigener Beschreibung nutzen `clearAndSetSemantics`, sonst wird doppelt vorgelesen.
- `AnimatedContent` mit `contentKey` als stabilem Text; keine Aufzählungswerte im Schlüssel (Hashwerte ändern sich je Prozess).
- Android-Zustand mit `rememberSaveable`; eigene Typen über die Textform in `kern/Zustand.kt` bzw. `Einstellung.alsText()`.
- Textfarben brauchen mindestens 4,5 : 1 Kontrast.

## Befehle

- Web (`apps/web/`): `npm run build`, `npm test`, `npm run lint`
- Android (`apps/android/`): `./gradlew assembleDebug testDebugUnitTest`
- Apple (`apps/apple/`): `(cd RechenmausKern && swift test)` und `xcodebuild -project Rechenmaus.xcodeproj -scheme Rechenmaus -destination 'generic/platform=iOS' CODE_SIGNING_ALLOWED=NO build`
- Apple im Simulator: UI-Test `Rundgang` mit `TEST_RUNNER_FOTOS=<ordner> xcodebuild … -destination 'platform=iOS Simulator,id=<ID>' test` (App vorher mit `xcrun simctl uninstall` entfernen)

Mindestversionen: iOS 18, watchOS 11, Android 8 (API 26).

## Dokumentation

- Jeden Arbeitsschritt in `Dokumentation.md` festhalten, ohne dass danach gefragt wird.
- Obsidian-Format: YAML-Frontmatter (`updated` aktualisieren), Wikilinks für Querverweise.
- Warnungen, Hinweise und Informationen immer als Callouts (`[!info]`, `[!note]`, `[!tip]`, `[!warning]`, `[!important]`, `[!danger]`, `[!question]`).
- Neue Schritte als `## Schritt N – …` mit Datum anhängen; „Offene Fragen“ und „Nächste Schritte“ aktuell halten.
- Dokumentation zusammen mit der jeweiligen Änderung committen.
- Sprache: Deutsch.

## User Stories

- Neue Anforderungen als User Story in `docs/User-Stories.md` festhalten (Vorlage und Regeln stehen dort).
- Status und Akzeptanzkriterien aktuell halten, wenn eine Story umgesetzt wird.

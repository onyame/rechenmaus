---
title: Rechenmaus – Dokumentation
created: 2026-11-29
updated: 2026-12-26
tags:
  - projekt/rechenmaus
  - dokumentation
---

# Rechenmaus – Dokumentation

Arbeitsprotokoll für [[README|Rechenmaus]]: eine Mathe-App für die Grundschule, die mit der 1. Klasse (Erstis) beginnt.

> [!info] Plattformen
> Web (Desktop und mobil), Android, iOS (iPhone und iPad), watchOS.

## Schritt 1 – Name und Projektstruktur (2026-11-29)

- Name festgelegt: **Rechenmaus**. Er passt zur Mäuseklasse und ist kurz genug für die Apple Watch.
- Projektordner `Rechenmaus/` im Vault angelegt.
- Struktur:
  - `apps/web/`, `apps/android/` und `apps/apple/` (iOS und watchOS) für die Apps
  - `shared/inhalte/` für Aufgaben, `shared/design/` für das Erscheinungsbild
  - `docs/` für Konzepte
- [[CLAUDE|CLAUDE.md]] mit den Regeln für diese Dokumentation angelegt.
- `.gitignore`, `.editorconfig` und Git-Repository angelegt.

> [!warning] Projekt liegt im Obsidian-Vault
> Später entstehen Ordner wie `node_modules/`, `build/` oder `DerivedData/`. Sie können Obsidian langsam machen, weil Obsidian alle Dateien im Vault einliest. Diese Ordner in Obsidian unter *Einstellungen → Dateien und Links → Ausgeschlossene Dateien* ausschließen oder den Code-Teil außerhalb des Vaults ablegen.

> [!note] Struktur noch ohne Technik
> Die Ordner enthalten bisher nur Beschreibungen. Sie werden befüllt, sobald die Technik feststeht.

## Schritt 2 – Projekt aus dem Vault verschoben (2026-11-29)

- Projekt von `~/Documents/Andreas' Vault/Rechenmaus` nach `~/Development/Rechenmaus` auf dem Mac mini verschoben. Die Git-Historie ist erhalten.
- Wikilinks angepasst: Sie zeigen jetzt ohne Pfad auf die Dateien im Projekt, z. B. `[[Dokumentation]]` statt `[[Rechenmaus/Dokumentation|Dokumentation]]`.

> [!tip] Warnung aus Schritt 1 erledigt
> Build-Ordner wie `node_modules/` liegen jetzt nicht mehr im Vault und machen Obsidian nicht langsam.

> [!info] In Obsidian öffnen
> Der Ordner `~/Development/Rechenmaus` lässt sich bei Bedarf als eigener Vault öffnen (*Ordner als Vault öffnen*). Die Wikilinks funktionieren dort.

## Schritt 3 – Technologie festgelegt (2026-11-29)

- Jede Plattform bekommt ihre eigene passende Technik. Android und Apple werden **nativ** entwickelt. Details in [[Technologie]].
  - **Web:** TypeScript, React, Vite, PWA (offline nutzbar), IndexedDB
  - **Android:** Kotlin, Jetpack Compose, Material 3, Gradle (Kotlin DSL), Room, DataStore
  - **Apple:** Swift 6, SwiftUI, SwiftData. Ein Xcode-Projekt mit iOS-App (iPhone und iPad) und watchOS-App, dazu das gemeinsame Swift Package `RechenmausKern`
- Gemeinsame Inhalte als JSON mit JSON Schema in `shared/inhalte/`. Neuer Ordner `shared/inhalte/testfaelle/` für Testfälle, die alle Plattformen prüfen.
- READMEs der Apps und [[CLAUDE|CLAUDE.md]] um die Technik ergänzt.
- Vorhandene Werkzeuge auf dem Mac mini geprüft: Xcode 27.2, Android Studio mit SDK, OpenJDK 25, Node.js 26.

> [!warning] Logik dreimal
> Die Aufgabenlogik entsteht in TypeScript, Kotlin und Swift. Die gemeinsamen Testfälle sorgen dafür, dass alle Apps gleich rechnen.

> [!note] Noch kein Code
> Die Projekte selbst (Vite-Projekt, Android-Studio-Projekt, Xcode-Projekt) sind noch nicht angelegt.

## Schritt 4 – Mindestversionen und Projekte angelegt (2026-11-29)

- Mindestversionen festgelegt: **iOS/iPadOS 18**, **watchOS 11**, **Android 8 (API 26)**. Versionsstände in [[Technologie]].
- Drei lauffähige Projekte angelegt. Jedes zeigt dieselbe Startseite mit einer Beispielaufgabe (3 + 4) und drei großen Antwortknöpfen.
  - **Web** (`apps/web/`): Vite-Projekt mit React 19 und TypeScript 7, PWA-Manifest auf Deutsch, Maus-Favicon. Logik in `src/kern/aufgaben.ts`.
  - **Android** (`apps/android/`): Gradle-Projekt mit Gradle Wrapper 9.9.3, AGP 9.5.3, Kotlin 2.4.21 und Jetpack Compose. App-ID `de.rechenmaus`.
  - **Apple** (`apps/apple/`): `Rechenmaus.xcodeproj` mit iOS-App (iPhone und iPad) und eigenständiger watchOS-App, die in die iOS-App eingebettet ist. Beide nutzen das lokale Swift Package `RechenmausKern`.
- Die Aufgabenlogik (`Aufgabe`, `ergebnis`, `istRichtig`) gibt es auf jeder Plattform, mit denselben zwei Tests.
- `.gitignore` um `.kotlin/`, `.build/` und `.swiftpm/` ergänzt, `.gitattributes` für Zeilenenden angelegt, READMEs der Apps und [[CLAUDE|CLAUDE.md]] mit Befehlen ergänzt.

Geprüft:

| Plattform | Build | Tests |
|---|---|---|
| Web | ✅ `npm run build` (mit Service Worker), ✅ `npm run lint` | ✅ 2 Tests (Vitest) |
| Android | ✅ `./gradlew assembleDebug` | ✅ 2 Tests (JUnit) |
| Apple | ✅ `xcodebuild` für iOS-Geräte ohne Signatur, Watch-App ist eingebettet | ✅ 2 Tests (`swift test`) |

> [!info] Android-SDK 37.2 nachinstalliert
> Compose braucht mindestens compileSdk 37.1. Gradle hat die Plattform 37.2 beim ersten Build selbst nach `~/Library/Android/sdk` installiert.

> [!info] Xcode-Projekt ohne Generator
> Eine Installation von XcodeGen über Homebrew war nicht erlaubt. Das Xcode-Projekt ist deshalb direkt geschrieben. Es nutzt synchronisierte Ordner, sodass neue Dateien automatisch dazukommen.

> [!warning] Keine Simulatoren installiert
> Auf dem Mac mini sind keine iOS- oder watchOS-Simulatoren installiert. Gebaut wurde nur für echte Geräte, ohne Signatur. Zum Ausprobieren in Xcode unter *Settings → Components* die Simulatoren für iOS 27.2 und watchOS 27.2 laden.

> [!warning] npm audit
> `npm audit` meldet 4 mittlere Schwachstellen in `glob` und `minimatch`. Sie kommen über `vite-plugin-pwa` → `workbox-build`, die nur beim Bauen laufen und nicht in der fertigen App landen.

> [!note] Noch nicht eingebaut
> Room, DataStore, SwiftData, WatchConnectivity, IndexedDB, Playwright und das Laden der JSON-Inhalte kommen, sobald sie gebraucht werden.

## Schritt 5 – Datei für User Stories angelegt (2026-11-29)

- [[User-Stories]] in `docs/User-Stories.md` angelegt mit:
  - Rollen (Kind, Eltern, Lehrkraft)
  - Vorlage für neue Stories („Als … möchte ich … damit …“ mit Akzeptanzkriterien)
  - Regeln für Nummern (`US-001` …), Priorität (Muss, Soll, Kann) und Status (Entwurf → Bereit → In Arbeit → Fertig)
  - Übersichtstabelle mit Links zu den einzelnen Stories
- Fünf erste Stories aus dem bisherigen Stand abgeleitet: Plus-Aufgabe lösen, Rückmeldung zur Antwort, Ohne Lesen bedienen, Ohne Internet üben, Kurz auf der Apple Watch üben.
- Verweis auf die Datei in [[CLAUDE|CLAUDE.md]] ergänzt.

> [!note] Erste Stories sind Entwürfe
> Die Stories beruhen auf den bisherigen Entscheidungen. Sie sollten geprüft und ergänzt werden.

## Schritt 6 – Grundsatz: Daten als Markdown (2026-11-29)

- Grundsatz festgelegt: **Alle Daten werden lokal als Markdown-Dateien im Obsidian-Format gespeichert.** Ausbaustufen:
  1. lokal speichern
  2. später Synchronisation zwischen den Plattformen
  3. später ein Obsidian-Vault als Dashboard für Eltern, Lehrkräfte und Kinder
- Konzept in [[Datenspeicherung]] angelegt:
  - Ordner `Kinder/<id>/Profil.md` und `Kinder/<id>/Einheiten/<datum>-<uhrzeit>-<gerät>.md`
  - Frontmatter als Datenquelle, mit `format_version`
  - eine Datei pro Übungseinheit und Gerät, nach dem Speichern unveränderlich, damit die Synchronisation keine Konflikte erzeugt
  - Speicherort je Plattform
- [[Technologie]] angepasst: Room, DataStore, SwiftData und IndexedDB entfallen (aus Schritt 3 und 4). Stattdessen Dokumente-Ordner (iOS), Storage Access Framework (Android), Origin Private File System (Web) und Übertragung von der Watch ans iPhone.
- [[User-Stories]] um US-006 bis US-010 ergänzt: Speichern als Markdown, Abgleich zwischen Geräten, Dashboards für Eltern, Lehrkräfte und Kinder.
- [[CLAUDE|CLAUDE.md]] um den Abschnitt „Daten“ ergänzt.

> [!warning] Web-App
> Browser können keine frei sichtbaren Dateien schreiben. Die Web-App speichert die Markdown-Dateien im privaten Browser-Speicher und bietet Export und Import an.

> [!danger] Datenschutz
> Die Dateien enthalten Namen und Lernergebnisse von Kindern und sind unverschlüsselt. Vor Synchronisation und Dashboard klären, wer die Daten sehen darf.

## Schritt 7 – Fragen zu Daten und Dashboard zurückgestellt (2026-11-29)

- Die Fragen zu Synchronisation, Dashboard-Vault, Datenweg zur Lehrkraft und Datenschutz werden erst geklärt, wenn die Grundfunktionen der App fertig sind.
- Als **Grundfunktionen** gelten alle Muss-Stories in [[User-Stories]]: US-001 bis US-004 und US-006 (Aufgaben lösen, Rückmeldung, Bedienung ohne Lesen, offline üben, als Markdown speichern).
- Die Fragen stehen unter „Offene Fragen → Zurückgestellt bis zu den Grundfunktionen“. In [[Datenspeicherung]] sind sie ebenfalls als zurückgestellt markiert.

> [!note] Bis dahin
> Das Profil speichert einen frei wählbaren `anzeigename`. Das kann auch ein Spitzname sein. So bleibt die Datenschutzfrage offen, ohne die Umsetzung zu blockieren.

## Schritt 8 – Name und Klasse beim ersten Start (2026-11-29)

- Neue User Story [[User-Stories#US-011 – Name und Klasse beim ersten Start angeben|US-011]] (Muss): Beim ersten Start gibt das Kind einen Namen und die Jahrgangsstufe (1 bis 4) an. Ab da spricht die App es mit dem Namen an.
- Umgesetzt in **Web, Android und iOS**:
  - Anmeldeseite mit „✏️ Wie heißt du?“ (höchstens 20 Zeichen), „🎒 In welche Klasse gehst du?“ (vier große Knöpfe) und „Los geht's! ▶️“
  - Profil wird als `Kinder/<id>/Profil.md` gespeichert und beim nächsten Start gelesen. Die Startseite zeigt „Hallo <Name>!“.
  - Profil-Logik je Plattform: `apps/web/src/kern/profil.ts` und `speicher.ts`, `apps/android/.../kern/Profil.kt` und `Speicher.kt`, `apps/apple/RechenmausKern/.../Profil.swift` und `Speicher.swift`
- Erste gemeinsame Testfälle: `shared/inhalte/testfaelle/profil.json` mit 7 Namen (u. a. Umlaute, Leerzeichen, Anführungszeichen, Emoji). Alle drei Plattformen prüfen, dass sie dieselbe ID und genau dieselbe Markdown-Datei erzeugen und sie wieder lesen können.
- [[Datenspeicherung]]: Profil-Format angepasst (`jahrgangsstufe` statt `klasse`, Texte in Anführungszeichen, `einstellungen` erst später).

Speicherorte:

| Plattform | Ort |
|---|---|
| Web | Origin Private File System des Browsers |
| Android | App-Ordner auf dem Gerät (`getExternalFilesDir`) |
| iOS | Dokumente-Ordner, in der Dateien-App unter „Auf meinem iPhone/iPad → Rechenmaus“ sichtbar |

Geprüft:

| Plattform | Build | Tests |
|---|---|---|
| Web | ✅ | ✅ 10 Tests |
| Android | ✅ | ✅ 5 Tests |
| Apple | ✅ iOS mit eingebetteter Watch-App | ✅ 5 Tests |

> [!warning] Oberflächen nicht ausprobiert
> Geprüft sind Build, Logik und Speichern. Die Anmeldeseiten selbst wurden noch nicht im Browser, Emulator oder Simulator angeklickt: Playwright und die iOS-Simulatoren sind auf dem Mac mini nicht installiert.

> [!info] Android-Speicherort vorläufig
> Der Ordner `Android/data/de.rechenmaus/files` ist für Obsidian nicht direkt erreichbar. Laut [[Datenspeicherung]] wählen Eltern später einen Ordner über das Storage Access Framework.

> [!note] Apple Watch
> Die Watch-App fragt nicht selbst nach dem Namen, denn Tippen auf der Uhr ist für Kinder zu mühsam. Sie soll Name und Klasse vom iPhone übernehmen. Das kommt später.

## Schritt 9 – Jahrgänge Ersti bis Vierti (2026-11-29)

- Bezeichnungen der Jahrgänge wie an der KGS Mainzer Straße übernommen: **1 Ersti, 2 Zweiti, 3 Dritti, 4 Vierti**.
- Die Knöpfe auf der Anmeldeseite zeigen groß die Zahl und darunter die Bezeichnung (Web, Android, iOS).
- **Mäuseklasse** ist der Name einer einzelnen Klasse im Jahrgang Ersti, nicht des ganzen Jahrgangs. Das automatische `klassenname: "Mäuseklasse"` im Profil entfällt deshalb.
- Profil-Format: Neu ist `jahrgangsname` (z. B. `"Ersti"`). Der Text lautet jetzt z. B. „Mia gehört zu den Erstis (1. Klasse).“ Gemeinsame Testfälle, [[Datenspeicherung]], [[User-Stories]], README, [[CLAUDE|CLAUDE.md]] und die PWA-Beschreibung angepasst.
- Android: Die gemeinsamen Testfälle sind jetzt als Eingabe der Gradle-Tests eingetragen. Ändert sich die JSON-Datei, laufen die Tests neu.
- Geprüft: Web ✅ (10 Tests), Android ✅ (5 Tests), Apple ✅ (5 Tests, iOS-Build).

> [!info] Quelle der Bezeichnungen
> Die Bezeichnungen stammen vom Nutzer. Online ließen sie sich nicht nachprüfen.

> [!note] Format-Version bleibt 1
> Es gibt noch keine gespeicherten Profile außerhalb der Entwicklung. Deshalb bleibt `format_version: 1`.

## Schritt 10 – Rechenart und Zahlenraum wählen (2026-11-29)

- Neue User Story [[User-Stories#US-012 – Rechenart und Zahlenraum wählen|US-012]] (Muss).
- Nach der Begrüßung kommt eine **Auswahlseite**:
  - „🧮 Was möchtest du rechnen?“: Plus `+`, Minus `−`, Mal `·`, Geteilt `:`
  - „🔢 Bis zu welcher Zahl?“: bis 10, 20, 100, 1000
  - vorbelegt mit Plus und dem Zahlenraum des Jahrgangs
- Danach kommt die **Übungsseite**: Sie zeigt zufällige Aufgaben mit drei Antworten zur Auswahl und zählt Käsestücke 🧀 für richtige Antworten. Nach einer richtigen Antwort kommt nach kurzer Pause die nächste Aufgabe. ⬅️ führt zurück zur Auswahl.
- Regeln für gültige Aufgaben, Erzeugung und Antwortmöglichkeiten in [[Aufgaben]] (`docs/Aufgaben.md`) festgelegt. Wichtigste Punkte:
  - keine negativen Ergebnisse
  - Geteilt immer ohne Rest
  - bei Mal und Geteilt ist ein Faktor bzw. der Teiler höchstens 10
- Neue gemeinsame Testfälle `shared/inhalte/testfaelle/aufgaben.json`: Rechenarten, Zahlenräume, 4 Rechenbeispiele, 21 gültige oder ungültige Aufgaben. Zusätzlich erzeugt jede Plattform je Rechenart und Zahlenraum 500 Zufallsaufgaben und prüft sie.
- Umgesetzt in Web (`Auswahl.tsx`, `Ueben.tsx`), Android (`Auswahl.kt`, `Ueben.kt`, gemeinsamer `Wahlknopf`) und iOS (`Auswahl.swift`, `Ueben.swift`, `Wahlknopf.swift`). Die Watch zeigt jetzt zufällige Plus-Aufgaben bis 10.
- Android: Auswahlknöpfe auf 76 dp verkleinert, damit vier nebeneinander auch auf schmale Handys (360 dp) passen.

Geprüft:

| Plattform | Build | Tests |
|---|---|---|
| Web | ✅ | ✅ 50 Tests |
| Android | ✅ | ✅ 7 Tests |
| Apple | ✅ iOS mit Watch-App | ✅ 7 Tests (davon 1 mit 16 Kombinationen) |

> [!warning] Oberflächen nicht ausprobiert
> Wie in Schritt 8: Geprüft sind Build und Logik. Die Seiten wurden noch nicht im Browser, Emulator oder Simulator bedient.

> [!note] Noch nicht gespeichert
> Die Übungen werden noch nicht als Einheit gespeichert (US-006). Die Käsestücke beginnen bei jedem Start wieder bei 0.

## Schritt 11 – Übungsmodus und Testmodus (2026-11-29)

- Neue User Stories (alle Muss):
  - [[User-Stories#US-013 – Üben ohne Zeitbegrenzung|US-013]] Üben ohne Zeitbegrenzung
  - [[User-Stories#US-014 – Test mit Aufgabenzahl und Zeit|US-014]] Test mit Aufgabenzahl und Zeit
  - [[User-Stories#US-015 – Testergebnisse speichern und auswerten|US-015]] Testergebnisse speichern und auswerten
- **Auswahlseite:** Oben stehen die Modi 🏋️ Üben und 📝 Test. Im Test kommen dazu „📋 Wie viele Aufgaben?“ (5, 10, 20, 30; vorgewählt 10) und „⏱️ Wie viel Zeit?“ (1, 2, 5, 10 Minuten; vorgewählt 5). Neu ist auch der Knopf „📊 Meine Tests“.
- **Testlauf:** Oben stehen Nummer und Restzeit, in den letzten 10 Sekunden ist die Uhr rot. Jede Aufgabe wird einmal beantwortet, ohne Rückmeldung. Das Ende kommt nach der letzten Aufgabe oder bei Zeitablauf, dann zählen die restlichen Aufgaben als offen ⏰.
- **Auswertung** direkt nach dem Test, mit Aufgabenliste (Lösung, Antwort, ✅, ❌ oder ⏰).
- **📊 Meine Tests:** Liste aller gespeicherten Tests, die neuesten zuerst.
- **Speichern:** Jeder Test wird als `Kinder/<id>/Einheiten/<JJJJ-MM-TT-hhmmss>-<plattform>.md` mit `typ: test` gespeichert. Format in [[Datenspeicherung]], Modi in [[Aufgaben]].
- Neue gemeinsame Testfälle `shared/inhalte/testfaelle/test.json`: 3 Tests mit Dateiname, Markdown und Zusammenfassung, erzeugt von einem Python-Referenzskript. Alle Plattformen schreiben die Datei Zeichen für Zeichen gleich und lesen die Zusammenfassung wieder.
- **Aufräumarbeiten:**
  - Frontmatter-Lesen, YAML-Text, Zeitstempel und Minutentext je Plattform in ein eigenes Modul ausgelagert (`markdown.ts`, `Markdown.kt`, `Markdown.swift`). Das Profil nutzt es mit.
  - iOS: Startzeit und Aufgaben des Tests liegen in `@State`, damit sie nicht neu beginnen, wenn SwiftUI die Ansicht neu erzeugt.
  - Android: Die App übernimmt Drehungen selbst (`configChanges`), damit ein laufender Test beim Drehen nicht neu startet.
  - Android: Die Auswahlseite lässt sich scrollen, weil sie im Testmodus länger ist.

Geprüft:

| Plattform | Build | Tests |
|---|---|---|
| Web | ✅, Lint ohne Hinweise | ✅ 57 Tests |
| Android | ✅ | ✅ 12 Tests |
| Apple | ✅ iOS mit Watch-App | ✅ 12 Tests |

> [!warning] Oberflächen nicht ausprobiert
> Die Logik und das Speichern sind getestet. Testlauf, Uhr und Auswertung wurden noch nicht im Browser, Emulator oder Simulator bedient.

> [!info] Annahmen
> Die Auswahlwerte für Anzahl (5, 10, 20, 30) und Zeit (1, 2, 5, 10 Minuten) und „keine Rückmeldung während des Tests“ sind Vorschläge. Sie lassen sich leicht ändern.

> [!note] Apple Watch
> Die Watch hat weiterhin nur den Übungsmodus (Plus bis 10).

## Schritt 12 – Repository auf GitHub (2026-11-29)

- Privates Repository [onyame/rechenmaus](https://github.com/onyame/rechenmaus) angelegt und `main` mit allen bisherigen Commits gepusht. `origin/main` ist als Upstream eingetragen.
- Vor dem Push geprüft: keine Build-Ordner, `node_modules`, `local.properties` oder Zugangsdaten im Repository.

> [!info] Privat
> Das Repository ist privat. Öffentlich machen geht jederzeit unter *Settings → General → Danger Zone → Change visibility* oder mit `gh repo edit onyame/rechenmaus --visibility public --accept-visibility-change-consequences`.

> [!note] Push-Anmeldung
> Git selbst hat keine gespeicherten GitHub-Zugangsdaten. Gepusht wurde mit der Anmeldung der GitHub-CLI (`gh`). Für dauerhaft einfaches `git push` einmal `gh auth setup-git` ausführen.

## Schritt 13 – Visuelles Design und Installation auf dem Moto (2026-11-29)

- **Design** kindgerecht und an der KGS Mainzer Straße orientiert, Beschreibung in [[Design]]:
  - Schul-Lila `#332565` aus dem Logo, dazu Käse-Gelb, warmes Papier als Hintergrund und Signalfarben für richtig, falsch und offen
  - große runde Knöpfe mit Sockel, weiße Karten, lila Kopfleiste
  - alle Textfarben mit mindestens 4,5 : 1 Kontrast geprüft
- **Farben** gemeinsam festgelegt in `shared/design/farben.json`.
- **Logo:** Zuerst war ein anderes Logo (Schulgebäude) vorgesehen. Auf Wunsch ersetzt durch das Logo **„Mainzig Artig – KGS“**. Es wurde zugeschnitten, der Hintergrund durchsichtig gemacht, und es gibt eine lila und eine weiße Fassung (`shared/design/logo/`). Groß auf der Anmeldeseite, klein in der Kopfleiste.
- **Web:** neues Stylesheet mit CSS-Variablen, Karten, Kopfleiste. PWA-Farbe jetzt Lila.
  - Mit Chrome ohne Fenster über das DevTools-Protokoll durchgeklickt (Handy 390 px und Tablet 1024 px): Anmeldung, Auswahl, Üben, Test, Auswertung, Meine Tests.
  - Gefundene Mängel behoben: vier Knöpfe pro Reihe auf dem Handy, Rückmeldung näher an den Antworten, Tabellen ohne Umbruch in der Rechnung, Namensfeld unter der Frage, Testaufgabe mittig.
  - Der gespeicherte Test im Browser-Speicher hatte das erwartete Markdown-Format.
- **Android:** neue Datei `Design.kt` mit Farben, Theme und Bausteinen. Alle Seiten umgestellt, Logo als Bild-Ressource.
  - Statusleiste mit dunklen Symbolen.
  - Statt ✅ und ❌ zeigt die Auswertung farbige Zeichen ✓ und ✗, weil die Emoji-Schrift von Android 9 ✅ nur blass grau zeigt.
- **Installiert auf dem Moto g6 plus** (Android 9) per USB. Durchgeklickt: Anmeldung, Auswahl, Üben (falsch und richtig), Test mit Uhr, Auswertung, Meine Tests. Danach die App-Daten gelöscht, damit die App mit der leeren Anmeldeseite startet.
- **iOS:** neue Datei `Design.swift` mit Farben und Bausteinen (Knöpfe mit Sockel, Karte, Kopf, Pille), Logo im Asset-Katalog. Alle Seiten umgestellt.
- Screenshots in `docs/bilder/`.

Geprüft:

| Plattform | Build | Tests | Angesehen |
|---|---|---|---|
| Web | ✅, Lint ohne Hinweise | ✅ 57 | ✅ Chrome, Handy und Tablet |
| Android | ✅ | ✅ 12 | ✅ Moto g6 plus |
| Apple | ✅ iOS mit Watch-App | – (Kern unverändert) | ❌ keine Simulatoren |

> [!warning] Nutzungsrechte am Logo
> Das Logo gehört der KGS Mainzer Straße. Vor einer Veröffentlichung die Erlaubnis der Schule einholen.

> [!note] Apple Watch
> Die Watch-App hat das neue Design noch nicht.

## Schritt 14 – Rechenarten kombinieren (2026-11-29)

- Die Rechenart ist jetzt eine **Mehrfachauswahl**: Antippen wählt an oder ab, mindestens eine bleibt gewählt. Unter der Frage steht „Du kannst mehrere wählen.“
- Jede Aufgabe bekommt zufällig eine der gewählten Rechenarten, im Übungs- und im Testmodus.
- Texte nennen die Auswahl in fester Reihenfolge, z. B. „Plus, Minus und Mal bis 20“ (Auswertung, Meine Tests, Markdown).
- **Testformat 2:** `rechenarten: [plus, minus]` statt `rechenart: plus`. Dateien im Format 1 bleiben lesbar. Beschreibung in [[Datenspeicherung]], Regeln in [[Aufgaben]].
- Das Referenzskript `shared/inhalte/testfaelle/erzeuge_test.py` liegt jetzt im Repository und erzeugt `test.json`. Neu darin: gemischte Tests und eine Datei im alten Format 1.
- Neue Funktionen je Plattform: Rechenarten sortieren, als Text zusammenfassen, gemischte Aufgabe erzeugen. Tests prüfen, dass nur gewählte Rechenarten vorkommen und alle gewählten auch auftreten.
- [[User-Stories#US-012 – Rechenart und Zahlenraum wählen|US-012]] ergänzt.

Geprüft:

| Plattform | Build | Tests | Angesehen |
|---|---|---|---|
| Web | ✅ | ✅ 60 | ✅ Chrome: Plus, Minus und Mal im Test gemischt, Datei mit `rechenarten: [plus, minus, mal]` |
| Android | ✅ | ✅ 14 | ✅ Moto: Auswahlseite mit Mehrfachauswahl |
| Apple | ✅ iOS mit Watch-App | ✅ 14 | ❌ keine Simulatoren |

> [!tip] Moto aktualisiert
> Nachträglich auf dem Moto g6 plus installiert (`adb install -r`). Das vorhandene Profil und die gespeicherten Tests bleiben dabei erhalten. Die Auswahlseite zeigt die Mehrfachauswahl.

## Schritt 15 – Ergebnis eintippen (2026-11-29)

- Neue User Story [[User-Stories#US-016 – Ergebnis eintippen|US-016]] (Muss).
- Auswahlseite: Neue Frage „✍️ Wie möchtest du antworten?“ mit 👆 Auswählen (vorgewählt) und 🔢 Eintippen.
- Neues Zahlenfeld je Plattform (`Zahlenfeld.tsx`, `Zahlenfeld.kt`, `Zahlenfeld.swift`):
  - gelbe Ziffertasten, ⌫ und ein grünes ✔
  - Anzeige der Eingabe in einem gelb umrandeten Feld
  - Web zusätzlich mit Tastatur
- Eingabelogik im Kern: `maxStellen` und `zifferAnhaengen` (keine führende Null, höchstens so viele Ziffern wie der Zahlenraum), mit Tests auf allen Plattformen.
- Üben: Bei einer falschen Zahl wird das Feld geleert. Test: ✔ speichert die Antwort und zeigt die nächste Aufgabe.
- **Testformat:** Neues Feld `antwortart: auswahl|eingabe` und die Zeile „Antworten: eingetippt“. Fehlt das Feld, gilt `auswahl`, deshalb bleibt die Formatversion 2. Das Referenzskript und `test.json` sind erweitert. Auswertung und „Meine Tests“ (🔢) zeigen die Antwortart.
- **Letzte Auswahl bleibt:** Nach Üben oder Test zeigt die Auswahlseite wieder die zuletzt gewählten Einstellungen (bisher wurde alles zurückgesetzt).
- Beschreibung in [[Aufgaben]] und [[Datenspeicherung]].

Geprüft:

| Plattform | Build | Tests | Angesehen |
|---|---|---|---|
| Web | ✅, Lint ohne Hinweise | ✅ 62 | ✅ Chrome: Üben falsch und richtig, Test mit 5 eingetippten Antworten, Datei mit `antwortart: eingabe` |
| Android | ✅ | ✅ 15 | ✅ Moto: Auswahl mit Antwortart, Zahlenfeld, falsche Eingabe wird geleert. Nur Übungsmodus, Liekes 11 gespeicherte Tests unverändert |
| Apple | ✅ iOS mit Watch-App | ✅ 15 | ❌ keine Simulatoren |

> [!info] Fernsteuerung des Moto
> Das Auslesen des Bildschirms (`uiautomator dump`) liefert manchmal eine veraltete Datei. Das Hilfsskript löscht sie jetzt vor jedem Auslesen.

## Schritt 16 – Vorschläge für Android-Design-Richtlinien (2026-12-04)

- Die Android-App mit den Richtlinien unter developer.android.com/design abgeglichen und Vorschläge in [[Android-Design-Vorschlaege]] festgehalten (noch nicht umgesetzt).
- Wichtigste Punkte:
  - Querformat: Die Übungsseite mit Zahlenfeld ist zu hoch (etwa 550 dp bei etwa 390 dp Höhe auf dem Moto).
  - Es fehlt ein eigenes App-Symbol.
  - Emojis bei Bedienelementen durch Material Symbols ersetzen.
  - Barrierefreiheit: Mehrfachauswahl als Checkbox, Uhr für TalkBack, große Schrift.
  - Predictive Back mit Rückfrage im Test.

> [!question] Entscheidung offen
> Welche Vorschläge sollen umgesetzt werden? Vorgeschlagene Reihenfolge am Ende von [[Android-Design-Vorschlaege]].

## Schritt 17 – Android: Querformat, App-Symbol, Symbole statt Emojis (2026-12-04)

Umsetzung der Punkte 1 bis 3 aus [[Android-Design-Vorschlaege]].

- **Querformat und große Bildschirme:**
  - Neue Seitenvorlage `Aufgabenseite` in `Design.kt` für Üben und Test: hochkant untereinander, bei wenig Höhe (Querformat) zweispaltig. Links stehen Kopfzeile, Aufgabe und Rückmeldung, rechts Antworten bzw. Zahlenfeld.
  - Bei unter 600 dp Höhe wird das Zahlenfeld kompakt (Tasten 80 × 50 dp).
  - Auswertung im Querformat zweispaltig (links Zusammenfassung und „Fertig“, rechts die Aufgabenliste).
  - Auswahlseite: Ab 720 dp Breite stehen im Testmodus Rechnen- und Test-Karte nebeneinander (Tablets).
  - Fehler behoben: `fillMaxWidth().widthIn(max = …)` hob die Breitengrenze auf. Jetzt `widthIn(max = …).fillMaxWidth()`, Karten und Kopfleiste bleiben auf breiten Bildschirmen mittig und begrenzt.
- **App-Symbol:** adaptives Symbol (`mipmap-anydpi-v26/ic_launcher.xml`) mit Mäusekopf auf Schul-Lila und einfarbiger Fassung für Android 13+. Beschreibung in [[Design]].
- **Symbole statt Emojis:**
  - Material Symbols Rounded als Vektorgrafiken (`res/drawable/symbol_*.xml`, aus dem offiziellen Google-Repository, Apache-Lizenz 2.0) für Zurück, Löschen, Fertig, Los, Uhr, richtig, falsch, offen.
  - Neue Bausteine `SymbolText` und `Pille` mit Symbol, `Hauptknopf` mit Symbol.
  - Käse-Zähler, Käse-Reihe, Aufgabennummer und Restzeit haben eine Beschreibung für TalkBack, die Rückmeldung wird angesagt (Live-Region).
- **Werkzeug:** `werkzeuge/android_geraet.py` steuert ein per USB verbundenes Android-Gerät: Texte und Beschreibungen finden, antippen, Screenshots, Drehen mit Wiederherstellen der Einstellungen. Bisher lag das Skript in `/tmp` und wurde von macOS gelöscht.

Geprüft auf dem Moto g6 plus (Android 9, Dichte 3,0, im Querformat etwa 670 × 335 dp):

| Prüfung | Ergebnis |
|---|---|
| App-Symbol im App-Menü | ✅ Mäusekopf auf Lila |
| Üben quer, Auswählen | ✅ Aufgabe links, Antworten rechts |
| Üben quer, Zahlenfeld | ✅ passt vollständig, falsche Eingabe wird geleert |
| Auswertung hoch und quer | ✅ Symbole statt ✅/❌, quer zweispaltig |
| Auswahlseite quer | ✅ Karten begrenzt und mittig, scrollbar |
| Auswahlseite Tablet (720 dp) | ❌ nicht geprüft, kein Tablet und kein Emulator gestartet |

![[bilder/android-querformat-zahlenfeld.jpg]]

![[bilder/android-auswertung-hoch-quer.jpg]]

> [!note] Daten auf dem Moto
> Für die Prüfung der Auswertung wurde ein kurzer Test gemacht und die entstandene Datei danach gezielt gelöscht. Liekes 13 Tests sind unverändert. Die Bildschirmdrehung wurde nach jeder Prüfung auf die vorige Einstellung zurückgesetzt.

## Schritt 18 – Android: Barrierefreiheit, Zurück-Geste, Zustand sichern (2026-12-05)

Umsetzung der Punkte 4 und 5 aus [[Android-Design-Vorschlaege]].

**Barrierefreiheit**
- `Wahlknopf` hat jetzt eine eigene Beschreibung für TalkBack: „bis 100“, „5 Aufgaben“, „1 Minute“, „1. Klasse, Ersti“, „Plus“ statt „+ Plus“ oder „100 bis“.
- Die Rechenarten sind **Ankreuzfelder** (`Role.Checkbox`, angekreuzt / nicht angekreuzt), alle anderen Wahlknöpfe Optionsfelder.
- Fragen werden ohne Schmuck-Emoji vorgelesen und sind als Überschrift markiert.
- Die Restzeit wird nur bei 1 Minute, 30 und 10 Sekunden sowie bei Ablauf angesagt (Live-Region).
- Aufgaben werden ausgesprochen vorgelesen („mal“, „geteilt durch“, „minus“, „gleich?“).
- **Große Schrift:** Neuer Baustein `PassenderText` (Compose `TextAutoSize`). Zahlen und Beschriftungen in Knöpfen fester Größe, die Aufgabe und die Eingabeanzeige verkleinern sich, statt abgeschnitten zu werden.

**Zurück-Geste und Zustand**
- `android:enableOnBackInvokedCallback="true"`: Ab Android 13 zeigt die Zurück-Geste eine Vorschau.
- Im Test fragt Zurück (Geste, Taste oder ⬅️) erst nach: „Test abbrechen? Der Test wird nicht gespeichert.“ mit „Weiter rechnen“ und „Abbrechen“.
- **Zustand sichern** mit `rememberSaveable`: Seite, letzte Auswahl, laufende Übung und laufender Test (Aufgaben, Antworten, Startzeit, Eingabe) überstehen, wenn Android die App im Hintergrund beendet. Die Textform steht in `kern/Zustand.kt` (mit Unit-Tests), die Einstellung in `Einstellung.alsText()`. Nach einem Neustart auf der Auswertung zeigt die App „Meine Tests“, weil der Test schon gespeichert ist.

Geprüft auf dem Moto g6 plus:

| Prüfung | Ergebnis |
|---|---|
| Bedienungshilfe-Struktur der Auswahlseite | ✅ Beschreibungen stimmen, Rechenarten ankreuzbar mit Zustand |
| Systemschrift 200 % | ✅ alles lesbar, nichts abgeschnitten, danach wieder 100 % |
| App im Hintergrund von Android beendet (`am kill`) | ✅ Test läuft danach an derselben Stelle weiter („2 / 5“, gleiche Aufgabe, Uhr weitergelaufen) |
| Zurück im Test | ✅ Rückfrage. „Weiter rechnen“ bleibt bei der Aufgabe, „Abbrechen“ führt zur Auswahl, keine Datei gespeichert |
| Vorschau der Zurück-Geste | ❌ erst ab Android 13, Moto hat Android 9 |
| Durchlauf mit TalkBack und Accessibility Scanner | ❌ noch nicht gemacht |
| Unit-Tests | ✅ 17 |

![[bilder/android-schrift-200.jpg]]

![[bilder/android-test-neustart-rueckfrage.jpg]]

> [!warning] Weißes Aufblitzen beim Start
> Beim Kaltstart ist kurz eine weiße Fläche zu sehen (zweites Bild oben). Das behebt Punkt 7 (Startbildschirm) aus [[Android-Design-Vorschlaege]].

> [!note] Einstellungen auf dem Moto
> Schriftgröße und Bildschirmdrehung wurden nach den Prüfungen auf die vorigen Werte zurückgesetzt. Liekes Tests sind unverändert.

## Schritt 19 – Android: Startbildschirm, Bewegung, Texte in Ressourcen (2026-12-05)

Umsetzung der Punkte 7 bis 9 aus [[Android-Design-Vorschlaege]].

**Startbildschirm**
- `core-splashscreen` 1.2.0 (funktioniert auch auf Android 9): Mäusekopf aus dem App-Symbol auf Schul-Lila, danach das Theme `Theme.Rechenmaus` mit Papier-Hintergrund. Das weiße Aufblitzen beim Kaltstart ist weg.
- Themes in `res/values/themes.xml`, Farben in `res/values/farben.xml`.

**Bewegung und Vibration**
- Seitenwechsel: kurzes Einblenden mit leichtem Gleiten (220 ms). Bei „Animationen entfernen“ in den Systemeinstellungen sofort.
- Üben: „Super!“ und „Versuch es noch mal!“ ploppen kurz auf. Der Käse-Zähler hüpft bei jedem neuen Käsestück.
- Vibration: kurz und unterschiedlich bei richtig (`Confirm`) und falsch (`Reject`), leicht beim Tippen auf dem Zahlenfeld (`KeyboardTap`). Folgt der Systemeinstellung „Vibration bei Berührung“.

**Texte in Ressourcen**
- Alle Texte der Oberfläche und für TalkBack in `res/values/strings.xml`, mit Mehrzahlformen (`plurals`) für Aufgaben, Minuten und Käsestücke.
- Neue Datei `Texte.kt`: Namen der Rechenarten, Aufzählungen („Plus, Minus und Mal“), Antwortart und das Vorlesen von Aufgaben aus Ressourcen.
- Texte in den gespeicherten Markdown-Dateien kommen weiter aus dem Kern, damit das Dateiformat nicht von der App-Sprache abhängt.
- `res/resources.properties` (`unqualifiedResLocale=de`) und `generateLocaleConfig`: Android 13+ kennt die Sprache der App.

**Dabei gefunden und behoben**
- TalkBack hätte Fragen, Aufgabe, Käse-Zähler, Nummer, Uhr und Eingabe **doppelt** vorgelesen (Text und Beschreibung). Diese Elemente nutzen jetzt `clearAndSetSemantics`.
- Mit den Seitenübergängen ging der **Zustand nach dem Beenden der App verloren**. Der Schlüssel der Überblendung enthielt Aufzählungswerte, deren Hashwerte sich mit jedem Prozess ändern. Jetzt gibt es einen stabilen Text-Schlüssel (`seitenSchluessel`).
- `werkzeuge/android_geraet.py` hat eine Suche mit Scrollen (`suche`).

Geprüft auf dem Moto g6 plus:

| Prüfung | Ergebnis |
|---|---|
| Kaltstart | ✅ Startbildschirm in Lila mit Mäusekopf, kein Weiß |
| Ansagen für TalkBack | ✅ jedes Element einmal („38 plus 18 gleich?“, „0 Käsestücke“) |
| Üben richtig und falsch | ✅ Rückmeldung farbig, Käse-Zähler zählt |
| App von Android beendet, Test läuft weiter | ✅ zweimal geprüft (gleiche Aufgabe und Nummer, Uhr weitergelaufen) |
| Texte aus Ressourcen | ✅ Auswertung und „Meine Tests“, z. B. „Plus und Minus bis 100“ |
| Vibration | ❓ ausgelöst, aber auf Screenshots nicht prüfbar |
| Unit-Tests | ✅ 17 |

![[bilder/android-startbildschirm.jpg]]

![[bilder/android-rueckmeldung.jpg]]

![[bilder/android-texte-auswertung.jpg]]

> [!note] Daten auf dem Moto
> Für die Prüfung wurde ein Test gemacht und die Datei danach gelöscht. Liekes 13 Tests sind unverändert.

## Schritt 20 – Apple-Apps: im Simulator gestartet und auf Android-Stand gebracht (2026-12-05)

Die iPhone/iPad-App lief bisher nur als Build ohne Signatur. Jetzt sind auf dem Mac mini iOS-Simulatoren installiert. Die App wurde gestartet, durchgeklickt und auf den Stand der Android-App gebracht.

**Wie bei Android (Schritte 17 bis 19)**
- **App-Symbol** mit Mäusekopf auf Schul-Lila, für iOS 18 zusätzlich dunkle und getönte Fassung. **Startbildschirm** in Lila mit Mäusekopf (`UILaunchScreen` in `Rechenmaus-Info.plist`). Erzeugt von `werkzeuge/apple_symbole.py`.
- **SF Symbols statt Emojis** für Zurück (`chevron.backward`), Löschen, Fertig, Los, Uhr, richtig, falsch, offen.
- **Querformat und iPad:** Seitenvorlage `Aufgabenseite` (zweispaltig bei wenig Höhe, kompaktes Zahlenfeld). Auswertung quer zweispaltig. Auf dem iPad (regular width) stehen im Testmodus Rechnen- und Test-Karte nebeneinander.
- **VoiceOver:**
  - Wahlknöpfe mit Beschreibung („bis 100“, „5 Aufgaben“, „1. Klasse, Ersti“).
  - Rechenarten als Schalter (ein/aus).
  - Fragen als Überschriften ohne Emoji, Aufgaben ausgesprochen („38 plus 18 gleich?“).
  - Rückmeldung und Restzeit (1 Minute, 30 und 10 Sekunden) werden angesagt.
- **Rückfrage** vor dem Abbrechen eines Tests („Test abbrechen?“, „Weiter rechnen“ / „Abbrechen“).
- **Bewegung und Vibration:**
  - Seitenwechsel mit Überblenden (bei „Bewegung reduzieren“ nur Blenden).
  - Rückmeldung ploppt auf, Käse-Zähler hüpft.
  - `sensoryFeedback` bei richtig, falsch, Auswahl und Zahlenfeld.
- **Große Schrift:** Fragen nutzen Textstile (Dynamic Type). Zahlen in festen Knöpfen verkleinern sich (`minimumScaleFactor`).

**Apple Watch:** Design in Schulfarben, gelbe Antwortknöpfe, Käse-Zähler, Vibration am Handgelenk, Aufgabe für VoiceOver ausgesprochen, App-Symbol.

**UI-Test „Rundgang“:** Neues Test-Ziel `RechenmausUITests` mit gemeinsamem Schema. Der Test geht die App einmal durch und speichert Screenshots:
- Anmeldung
- Üben mit Auswahl, falsch und richtig
- Zahlenfeld hochkant und quer
- Test mit 5 Aufgaben
- Auswertung „4 von 5 richtig“
- „Meine Tests“
- Rückfrage beim Abbrechen

Geprüft:

| Prüfung | Ergebnis |
|---|---|
| UI-Test auf iPhone 17 Pro (Simulator) | ✅ bestanden |
| UI-Test auf iPad (A16) (Simulator) | ✅ bestanden, Karten im Testmodus nebeneinander |
| App-Symbol und Startbildschirm | ✅ |
| Kern-Tests (`swift test`) | ✅ 15 |
| Build für Geräte mit Watch-App | ✅ |
| Auf echtem iPhone/iPad | ✅ siehe Schritt 22 |
| Apple Watch im Simulator | ✅ siehe Schritt 21 |

![[bilder/ios-iphone-rundgang.jpg]]

![[bilder/ios-iphone-quer.jpg]]

![[bilder/ios-ipad.jpg]]

![[bilder/ios-start.jpg]]

> [!warning] Signieren fehlt
> Für echte Geräte braucht Xcode ein Apple-Developer-Team (Xcode → Settings → Accounts). Ohne Team lassen sich die Apps nur im Simulator starten.

> [!note] Noch nicht wie bei Android
> - Zustand sichern, wenn iOS die App im Hintergrund beendet (Android: `rememberSaveable`)
> - Texte in einem String-Katalog
> Die SwiftUI-Texte sind schon lokalisierbare Schlüssel; der Katalog folgt, wenn eine zweite Sprache dazukommt.

## Schritt 21 – Apple Watch im Simulator (2026-12-05)

- watchOS-27.2-Simulator nachgeladen (`xcodebuild -downloadPlatform watchOS`, 3,9 GB).
- Watch-App für „Apple Watch SE 3 (44 mm)“ gebaut, installiert und gestartet: Plus-Aufgabe bis 10, drei gelbe Antwortknöpfe, Käse-Zähler in Schul-Lila.

![[bilder/watch-simulator.jpg]]

| Prüfung | Ergebnis |
|---|---|
| Build und Start im Watch-Simulator | ✅ |
| Antippen, richtig und falsch | ❌ nicht automatisiert (kein UI-Test-Ziel für watchOS). Die Logik ist dieselbe wie auf dem iPhone und durch die Kern-Tests abgedeckt |
| Auf echter Apple Watch | ❌ kein Zertifikat zum Signieren |

> [!note] Watch-App noch eingeschränkt
> Die Watch kennt nur Üben mit Plus bis 10. Name, Klasse und Auswahl sollen später vom iPhone kommen (US-005, US-011).

## Schritt 22 – Auf echtem iPhone getestet (2026-12-05)

- Gerät: „Appel 17“, **iPhone 17 Pro Max**, per USB.
- Signiert mit dem kostenlosen **Personal Team** (Andreas Schreiber). Xcode hat mit `-allowProvisioningUpdates` das Entwicklerzertifikat und die Profile angelegt. Die Team-ID wird nur beim Bauen übergeben (`DEVELOPMENT_TEAM=…`) und steht nicht im Projekt.
- Am iPhone nötig (einmalig, vom Nutzer erledigt): Entwicklermodus einschalten, Entwicklerzertifikat unter *Allgemein → VPN & Geräteverwaltung* vertrauen.
- Der UI-Test „Rundgang“ hängt Screenshots jetzt als Anhang an das Testergebnis, weil ein echtes Gerät keine Dateien auf den Mac schreiben kann. Export mit `xcrun xcresulttool export attachments`.
- **Ergebnis: Rundgang auf dem iPhone bestanden** (Anmeldung, Üben, Zahlenfeld hochkant und quer, Test, Auswertung, Meine Tests, Rückfrage).
- Danach aufgeräumt: Test-Programm entfernt, Rechenmaus frisch installiert (ohne Probeprofil).

![[bilder/ios-iphone-geraet.jpg]]

![[bilder/ios-iphone-geraet-quer.jpg]]

> [!warning] Kostenloses Konto
> Mit dem Personal Team installierte Apps laufen **7 Tage**, danach neu installieren. Höchstens **3 eigene Apps** gleichzeitig auf dem Gerät. Für länger laufende Installationen oder TestFlight braucht es das Apple Developer Program (99 € pro Jahr).

## Schritt 23 – Android auf Pixel und Samsung, Kita (2026-12-25)

- Debug-Version von Android auf zwei Geräten per `adb` installiert und gestartet:
  - Pixel 10a (`6B071JEA302030`): Startbildschirm mit Üben, Test und Meine Tests (Foto geprüft).
  - Samsung SM-A057F (`R7AX20DL0AR`): Anmeldung mit Klassenwahl (Foto geprüft).
- Beim ersten Installieren ist die Kita-Version auch auf dem Pixel gelandet, obwohl nur das Samsung gemeint war. Die alte Version gibt es nicht mehr, daher ließ sich das nicht zurücknehmen. Das Pixel wurde nicht gestartet und nichts gelöscht.
- Das Samsung verschwand während der Installation mehrfach aus `adb devices` und reagierte nicht mehr. Nach dem Neuverbinden lief die Installation durch.
- Neue Stufe **Kita** (Stufe 0) auf dem Anmeldebildschirm, nur Android:
  - `JAHRGANGSSTUFEN` ist jetzt `0..4`, `jahrgangsname(0)` ist „Kita“.
  - Vorgewählter Zahlenraum für Kita: 10.
  - Gespeicherte Datei: „… gehört zur Kita.“
- Android-Unit-Tests: 17 Tests, keine Fehler.

> [!warning] Kita ist noch nicht in den gemeinsamen Testfällen
> `shared/inhalte/testfaelle/profil.json` kennt Stufe 0 nicht. Web und Apple können eine Kita-Datei deshalb nicht einlesen. Das widerspricht CLAUDE.md, wonach neue Dateiformate zuerst als gemeinsame Testfälle festgelegt werden. Solange das offen ist, bleibt Kita nur in Android.

> [!note] Keine User Story für Kita
> Die Anforderung ist noch nicht in `docs/User-Stories.md` festgehalten.

## Schritt 24 – Erklärung bei falscher Antwort (2026-12-25)

- Beim Üben erscheint nach jeder falschen Antwort eine kurze Erklärung statt „Versuch es noch mal!“ (nur Android):
  - Oben steht „Du hast X geschrieben. Richtig ist Y.“ in Rot.
  - Darunter der Satz zur Rechnung, z. B. „Lege 6 Punkte und 13 Punkte zusammen. Das sind 19 Punkte.“
  - Dann das Mengenbild: Mengen in Rahmen, dazwischen „+“, „−“, „=“. Zehner als Stangen, Einer als Punkte, Gruppen bei Mal und Geteilt.
  - Bei Minus sind die weggenommenen Punkte hohl und rot.
  - Der Knopf „Nochmal rechnen“ setzt die Aufgabe zurück.
- Kern: `kern/Erklaerung.kt` mit `Mengenbild` (Zusammenlegen, Wegnehmen, Gruppen) und `Aufgabe.mengenbild()`. Anzeige in `Mengendarstellung.kt`, Texte in `strings.xml`.
- Ein Mengenbild ist nur Darstellung; die Logik dahinter ist im Kern und durch vier Unit-Tests abgedeckt (21 Tests insgesamt, alle grün).
- Auf dem Samsung geprüft: Plus (6 + 13), Mal (3 · 5 als drei Gruppen zu fünf), Minus mit 16 − 0 und mit 12 − 11 (hohle Punkte), „Nochmal rechnen“.
- Eine Null wird als „0“ gezeigt statt als leerer Rahmen.
- Geteilt ist im Code wie Mal umgesetzt, aber auf dem Gerät nicht geprüft.

> [!warning] Nur Android
> Web und Apple haben die Erklärung noch nicht. Die Texte liegen in Android-`strings.xml`, nicht im Kern. Für Web und Apple müssten sie in die gemeinsamen Testfälle wandern.

> [!bug] Grammatik „1 Punkte“
> Bei einem Punkt steht „1 Punkte“ statt „1 Punkt“. Das braucht eine Pluralunterscheidung in den Erklärungstexten.

> [!note] Test-Profil auf dem Samsung
> Zum Prüfen habe ich auf dem Samsung das Profil „Test“ (Ersti) angelegt. Es muss noch gelöscht werden.

> [!note] Gerät verbindet sich unzuverlässig
> Das Samsung war während der Arbeit mehrfach nicht in `adb devices`, obwohl es am Mac angezeigt wurde. Nach dem Entsperren und Freigeben des USB-Debuggings hat es wieder funktioniert.

Noch nicht committet.

## Offene Fragen

> [!question] Kita
> - Soll Kita auch auf Web, iOS und watchOS kommen? Dafür müssten die gemeinsamen Testfälle zuerst Stufe 0 festlegen.
> - Ist 10 der richtige Zahlenraum für Kita, und welche Rechenarten gibt es dort?
> - Passt der Text „gehört zur Kita“ in der gespeicherten Datei?

> [!question] Technik
> - App-ID und Bundle-IDs sind vorläufig `de.rechenmaus`. Für die Stores sollte die ID zu einer eigenen Domain passen. Welche Domain wird es?
> - Welches Apple-Developer-Team signiert die Apps?
> - Wo wird die Web-App gehostet (z. B. GitHub Pages, Netlify oder eigener Server)?

> [!question] Inhalte und Umfang
> - Welche Themen der 1. Klasse kommen zuerst (Zahlen bis 10 oder 20, Plus und Minus, Formen, Mengen)?
> - Kommen später Klasse 2 bis 4 dazu? Die Klasse kann schon gewählt werden, Inhalte gibt es aber nur für die 1. Klasse.
> - Sollen mehrere Kinder ein Gerät nutzen können (z. B. Geschwister)?
> - Sollen mehrere Rechenarten gemischt geübt werden können?
> - Testmodus: Passen die Auswahlwerte (5, 10, 20, 30 Aufgaben; 1, 2, 5, 10 Minuten)? Soll es während des Tests eine Rückmeldung geben?

> [!question] Recht
> - Ist „Rechenmaus“ als Name in den App-Stores und als Marke noch frei (DPMA, EUIPO)?
> - Erlaubt die KGS Mainzer Straße die Nutzung ihres Logos in der App?

### Zurückgestellt bis zu den Grundfunktionen

Diese Fragen werden geklärt, wenn die Grundfunktionen der App fertig sind (siehe Schritt 7).

> [!question] Daten und Dashboard
> - Über welchen Weg wird später synchronisiert (z. B. iCloud Drive, Obsidian Sync, Syncthing)?
> - Ein gemeinsamer Vault oder je einer für Eltern, Lehrkräfte und Kinder?
> - Wie kommen die Daten vieler Kinder zur Lehrkraft?

> [!question] Datenschutz
> - Reicht ein Spitzname statt des echten Namens (DSGVO)?
> - Wer darf welche Dateien sehen?

## Nächste Schritte

- [ ] Kita: Stufe 0 in `shared/inhalte/testfaelle/profil.json` festlegen und Web und Apple nachziehen
- [ ] Kita als User Story in `docs/User-Stories.md` aufnehmen
- [ ] Erklärung bei falscher Antwort als User Story aufnehmen (Vorschlag US-017, Akzeptanzkriterien aus US-002 ergänzen)
- [ ] Erklärung: „1 Punkt“ statt „1 Punkte“ (Pluralunterscheidung)
- [ ] Erklärung: Geteilt auf dem Gerät prüfen
- [ ] Erklärung: auf Web und Apple übertragen, Texte in die gemeinsamen Testfälle
- [x] Test-Profil „Test“ auf dem Samsung löschen (Schritt 26)
- [ ] Namen prüfen (App Store, Google Play, Markenregister, Domain)
- [x] Technik festlegen
- [x] Mindestversionen festlegen
- [x] Projekte anlegen: Vite-Projekt (Web), Android-Studio-Projekt, Xcode-Projekt mit iOS, watchOS und `RechenmausKern`
- [x] iOS-Simulatoren: App auf iPhone und iPad gestartet und geprüft
- [x] App auf echtem iPhone installiert und getestet (Personal Team)
- [ ] Apple Developer Program für TestFlight und länger laufende Installationen
- [ ] iOS: Zustand sichern, String-Katalog
- [x] Design auf die Apple Watch übertragen
- [x] Android: Querformat, App-Symbol, Symbole statt Emojis (Punkte 1–3 aus [[Android-Design-Vorschlaege]])
- [x] Android: Barrierefreiheit, Zurück-Geste, Zustand sichern (Punkte 4–5)
- [x] Android: Startbildschirm, Bewegung, Texte in Ressourcen (Punkte 7–9)
- [ ] Android: Material-3-Theme mit Farbrollen, Schrift und Formen (Punkt 6)
- [ ] Android: Durchlauf mit TalkBack und Accessibility Scanner
- [ ] Tablet-Layout im Emulator prüfen
- [ ] App-IDs und Signatur festlegen
- [ ] User Stories prüfen und ergänzen, Stories für Eltern und Lehrkräfte schreiben
- [ ] Anmeldeseiten im Browser, Emulator und Simulator ausprobieren
- [ ] Name und Klasse ändern können, Watch übernimmt das Profil vom iPhone (US-011)
- [ ] Übungseinheiten als Markdown speichern (US-006)
- [ ] Testmodus im Browser, Emulator und Simulator ausprobieren (Uhr, Zeitablauf, Auswertung)
- [ ] Alte Tests im Detail ansehen, Entwicklung über die Zeit zeigen (US-015)
- [ ] JSON Schema für Inhalte und Testfälle entwerfen
- [ ] Markdown-Format aus [[Datenspeicherung]] prüfen und in allen Apps umsetzen (US-006)
- [ ] Lerninhalte der 1. Klasse in `shared/inhalte/` beschreiben
- [ ] Maskottchen und Farben in `shared/design/` entwerfen

## Schritt 25 – Android: Namespace und App-ID (2026-12-25)

- Android-Namespace auf `net.andreas_schreiber.rechenmaus` gesetzt, App-ID (`applicationId`) auf `net.andreas_schreiber.rechenmaus` (Domain andreas-schreiber.net umgekehrt, Bindestrich zu Unterstrich) (`apps/android/app/build.gradle.kts`).
- Die Kotlin-Quellen bleiben im Ordner `de/rechenmaus`. Der Namespace legt nur fest, wo die `R`-Klasse liegt; dafür kommt in neun Dateien `import net.andreas_schreiber.rechenmaus.R` hinzu.
- In `AndroidManifest.xml` steht die Startaktivität jetzt voll qualifiziert als `de.rechenmaus.MainActivity`, weil `.MainActivity` sich über den Namespace auflösen würde.
- Geprüft: `assembleDebug` und `testDebugUnitTest` laufen durch (21 Tests grün). Die APK trägt die App-ID `net.andreas_schreiber.rechenmaus`.

> [!note] Offen
> Eine App-ID ändert sich nicht bei bestehenden Installationen: Eine auf dem Samsung installierte Version mit `de.rechenmaus` bleibt daneben bestehen und muss deinstalliert werden.

## Schritt 26 – Testprofil auf dem Samsung gelöscht (2026-12-25)

- Das Profil „Test“ (Ersti, Kinder-ID `test`) war das Testprofil aus Schritt 24. Es lag auf dem Samsung unter `Android/data/de.rechenmaus/files/Kinder/test/Profil.md`. Einheiten gab es dazu keine.
- Gelöscht wurde nur der Ordner `Kinder/test` über `adb shell rm -r`. Die App selbst kennt kein Löschen von Profilen; das ist offen (siehe unten).
- Geprüft: Nach dem Neustart zeigt die App auf dem Samsung wieder die Anmeldung „Hallo! Wie heißt du?“ ohne Profil.
- Das Samsung war zwischendurch nicht in `adb devices` zu sehen. Erst nach dem erneuten Anschließen durch den Nutzer wurde es erkannt.

> [!question] Profil löschen in der App
> Es gibt noch keine Funktion, mit der ein Kind in der App gelöscht werden kann. Bisher geht das nur über die Dateien. Soll das in die App (z. B. unter den Einstellungen mit Bestätigung)? Das wäre als User Story festzuhalten.

## Schritt 27 – UX-Prüfung Android: Namensfeld mit Label (2026-12-26)

- Die UX-Prüfung gegen Material 3 und die Projektregeln ergab neun Punkte. Umgesetzt wurde Punkt 1: Das Namensfeld auf der Anmeldung hatte kein Label, TalkBack las nur „Textfeld“ vor.
- Die Frage „Wie heißt du?“ ist jetzt das Label des Feldes (`Anmeldung.kt`). Der Text kommt aus `strings.xml` und wird über `ohneSchmuck` vom Schmuck-Emoji befreit.
- Geprüft: `assembleDebug` und `testDebugUnitTest` laufen durch. Nicht geprüft: TalkBack auf einem Gerät und das Aussehen auf dem Samsung.
- Offen aus der Prüfung: Emojis als Bedienelemente auf der Auswahlseite (Punkt 2), die fremde Farbe `DunkelGruen` (Punkt 3), die fehlende Dark-Theme-Entscheidung (Punkt 4) und die Aufräumarbeiten (Punkte 5 bis 8).

## Schritt 28 – Emojis als Bedienelemente durch Symbole ersetzt (2026-12-26)

- Die vier Auswahlknöpfe nutzen jetzt Material Symbols statt Emojis: Üben (`symbol_fitness_center`), Test (`symbol_edit_note`), Auswählen (`symbol_touch_app`) und Eintippen (`symbol_dialpad`). Die Symbole stammen aus `google/material-design-icons` (Rounded, gefüllt, 24 px) und liegen wie die übrigen in `res/drawable/`.
- `Wahlknopf` (`Design.kt`) bekommt den optionalen Parameter `symbol`. Ist er gesetzt, ersetzt er die große Zeile. Der Text bleibt die Beschriftung und die TalkBack-Beschreibung.
- Geprüft: `assembleDebug` und `testDebugUnitTest` laufen durch (mit `--rerun-tasks`).
- Nicht geprüft: das Aussehen auf dem Gerät.
- Offen: Die Emojis in der Textliste „Meine Tests“ (🔢 hinter dem Eintrag) und in der Pille „🧀 n“ sind Anzeige, keine Bedienelemente. Sie bleiben vorerst.

## Schritt 29 – Typografie-Rollen im Theme (2026-12-26)

- Punkt 5 der UX-Prüfung: Die Schriftgrößen standen direkt in den Bausteinen. Jetzt legt `RechenmausTheme` in `Design.kt` die Rollen `headlineLarge` (36 sp), `headlineMedium` (32 sp), `headlineSmall` (28 sp), `titleLarge` (22 sp) und `titleMedium` (18 sp) fest.
- Umgestellt: „Hallo!“ (Anmeldung), „Meine Tests“, die Kopfzeile, die Frage über den Knopfreihen und die Ergebnis-Überschrift („Geschafft!“ bzw. „Zeit um“).
- Die Überschriften sind jetzt als `heading()` markiert, damit TalkBack sie als Überschrift erkennt.
- Die Schriftgröße der Knöpfe, Zahlen und Erklärungstexte bleibt wie bisher direkt gesetzt. Das ist Absicht, sie sind keine Textrollen.
- Geprüft: `assembleDebug` und `testDebugUnitTest` laufen durch (mit `--rerun-tasks`). Nicht geprüft: das Aussehen auf dem Gerät.

## Schritt 30 – Fremde Farbe im Zahlenfeld (2026-12-26)

- Punkt 3 der UX-Prüfung: Der Sockel des grünen Prüfknopfs im Zahlenfeld war im Android-Code fest verdrahtet (`#0F4D29`). Die Projektregel verlangt, dass alle Farben aus `shared/design/farben.json` stammen.
- Ergänzt: `richtigDunkel` (`#0F4D29`) in `shared/design/farben.json`, dazu `Farben.RichtigDunkel` in `Design.kt`. `Zahlenfeld.kt` nutzt jetzt diesen Wert.
- Offen: Web (`apps/web/src/index.css`, Zeile 358) und Apple (`apps/apple/Rechenmaus/Zahlenfeld.swift`, Zeile 41) haben denselben Wert weiterhin fest eingetragen. Sie sollen auf den neuen Schlüssel umgestellt werden, wenn diese Plattformen angefasst werden.
- Geprüft: `assembleDebug` und `testDebugUnitTest` laufen durch (mit `--rerun-tasks`). Nicht geprüft: das Aussehen auf dem Gerät.

## Schritt 31 – Emoji-Texte aus dem Code in strings.xml (2026-12-26)

- Punkt 6 der UX-Prüfung: Texte mit Emojis standen im Code. Jetzt in `strings.xml`: `kaese_pille` („🧀 %1$d“ für den Käse-Zähler in der Übung), `kaese_schmuck` („🧀“) und `maus_schmuck` („🐭“) für die Auswertung.
- Das Dialpad-Emoji hinter „Meine Tests“ ist durch das Symbol `symbol_dialpad` ersetzt, mit der Beschreibung „Eintippen“ für TalkBack. Es steht nicht mehr als Text im Code.
- Bewusst unverändert: Die Markdown-Texte in `kern/Test.kt` und `kern/Profil.kt` (z. B. „# 🐭 Name“) kommen aus dem Kern, wie es die Projektregel für gespeicherte Dateien verlangt.
- Geprüft: `assembleDebug` und `testDebugUnitTest` laufen durch (mit `--rerun-tasks`). Nicht geprüft: das Aussehen auf dem Gerät.

## Schritt 32 – Ungenutzter Text entfernt (2026-12-26)

- Punkt 7 der UX-Prüfung: Der Text `noch_mal` („Versuch es noch mal!“) war seit Schritt 24 nicht mehr in Gebrauch und ist aus `strings.xml` entfernt. Eine Suche im Android-Code findet keine Verweise mehr.
- Geprüft: `assembleDebug` und `testDebugUnitTest` laufen durch (mit `--rerun-tasks`).

## Schritt 33 – Material-Leiste auf den Unterseiten (2026-12-26)

- Punkt 8 der UX-Prüfung, auf Wunsch umgesetzt: `Leiste` in `Design.kt` ist eine Material-Top-App-Bar mit Titel, Zurück-Pfeil links und Aktionen rechts. Sie ersetzt den runden Zurück-Knopf (`Zurueckknopf`, entfernt).
- Umgestellt: Üben (Titel „Üben“, Käse-Zähler rechts), Test (Titel „Test“, Aufgabenzähler und Zeit rechts, Zurück fragt nach), Meine Tests und das Ergebnis (Titel „Ergebnis“, neuer Text `ergebnis_titel`).
- Bewusst ohne Leiste: Anmeldung und Auswahl. Die Auswahl hat die Kopfleiste mit dem Schullogo als Markenfläche, die Anmeldung ist die Startseite. `docs/Design.md` beschreibt beide Fälle.
- Die Leiste hat keine eigenen Systemleisten-Abstände (`WindowInsets(0)`), weil die Seite schon im Innenabstand des Scaffold liegt.
- Geprüft auf dem Samsung: Üben, Test (Zeitablauf nach einer Minute), Ergebnis und Meine Tests. Die Rückkehr zur Auswahl funktioniert in allen vier Fällen.
- Nicht geprüft: Querformat mit der neuen Leiste (die Leiste nimmt dort Höhe weg) und TalkBack.
- Auf dem Samsung lag danach das Profil „Flake“ (Kita, mit einer Übungseinheit vom Testlauf um 11:43 Uhr). Es stammte aus meinem Test und ist gelöscht (nur der Ordner `Kinder/flake`).

## Schritt 34 – Dunkler Modus (Android, 2026-12-26)

> [!info] Auf Wunsch umgesetzt
> Punkt 4 der UX-Prüfung (Dark Theme). Die Entscheidung dafür kam im Gespräch. Umgesetzt nur für Android, Apple und Web folgen.

- Dunkle Werte in `shared/design/farben.json` unter „dunkel“, dazu die Farben für Schrift auf Gelb (`aufKaese`), auf Grün (`aufRichtig`) und die Füllung mit weißer Schrift (`fuellung`).
- `Farben` in `Design.kt` liefert je nach Modus die passende Farbe. `RechenmausTheme` liest `isSystemInDarkTheme()`. Der Zustand ist beobachtbar, damit ein Wechsel im laufenden Betrieb die Seite neu zeichnet.
- Textfarben und Füllungen sind getrennt: Die Zahl auf dem Antwortknopf und die Ziffern im Eingabefeld stehen auf Gelb (`AufKaese`), der Haken auf Grün (`AufRichtig`). Gewählte Knöpfe nutzen `Fuellung`, nicht mehr die Textfarbe.
- Fenster- und Systemleisten-Hintergrund: `res/values-night/farben.xml` (Hintergrund `#1B1433`), `MainActivity` setzt die Symbole je nach Modus.
- Geprüft auf dem Samsung im Dunkelmodus: Anmeldung, Auswahl, Üben mit Antwortknöpfen, Eingabefeld mit Ziffern. Wechsel hell/dunkel im laufenden Betrieb: Anmeldung zeichnet neu.
- Nicht geprüft: Ergebnis und Testlauf im Dunkelmodus, TalkBack, Kontrast der Platzhalter-Schrift im Namensfeld.
- Hinweis: Die Hintergrundfarben stehen in `MainActivity.kt` als Hex-Werte, weil `onCreate` vor dem Theme läuft. Sie müssen mit `farben.json` übereinstimmen.
- Offen: Web (`apps/web/src/index.css`) und Apple (`Design.swift`) haben noch keinen dunklen Modus.

## Schritt 35 – Android Style Guidelines in CLAUDE.md (2026-12-26)

- In `CLAUDE.md` unter „Design“ steht: Für Android immer die Android Style Guidelines (Material Design 3, Android-Bedienmuster) einhalten. Abweichungen nur mit Begründung in `docs/Design.md` oder `Dokumentation.md`.
- Zusätzlich ist `Leiste` in der Liste der wiederverwendeten Bausteine genannt.

## Schritt 36 – Release-Signatur vorbereitet (2026-12-26)

> [!warning] Schlüssel nicht committen
> Der Keystore und `keystore.properties` gehören nur auf den eigenen Rechner. Beide sind in `.gitignore`. Ohne Schlüssel und Passwörter lässt sich eine Version später nicht mehr aktualisieren. Passwörter in einem Passwortmanager ablegen und den Keystore sichern.

- `app/build.gradle.kts` signiert den Release-Build, wenn `apps/android/keystore.properties` existiert. Fehlt sie, bleibt der Release-Build unsigniert (Build bricht nicht ab).
- Schlüssel anlegen (einmalig, lokal):

```bash
keytool -genkeypair -v -keystore ~/Schluessel/rechenmaus-release.jks -alias rechenmaus -keyalg RSA -keysize 2048 -validity 10000
```

- Datei `apps/android/keystore.properties` mit diesen Schlüsseln:

```properties
storeFile=/Users/onyame/Schluessel/rechenmaus-release.jks
storePassword=<Store-Passwort>
keyAlias=rechenmaus
keyPassword=<Schlüssel-Passwort>
```

- Danach: `cd apps/android && ./gradlew assembleRelease`. Ergebnis: `app/build/outputs/apk/release/app-release.apk`.
- Bis dahin wurde die Release-APK nur mit dem lokalen Debug-Schlüssel signiert, damit sie sich auf dem Samsung installieren ließ. Diese Version ist nicht für die Veröffentlichung geeignet.
- Offen: Der Keystore ist noch nicht angelegt. Das macht der Eigentümer der App selbst.

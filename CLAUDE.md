# CLAUDE.md – Rechenmaus

Rechenmaus ist eine Mathe-App für die Grundschule. Sie beginnt mit der 1. Klasse (Mäuseklasse).
Plattformen: Web (Desktop und mobil), Android, iOS (iPhone und iPad) und watchOS.

## Projektstruktur

- `apps/web/`: Web-App
- `apps/android/`: Android-App
- `apps/apple/`: iOS- und watchOS-App
- `shared/inhalte/`: Aufgaben und Lernziele, die alle Plattformen gemeinsam nutzen
- `shared/design/`: Farben, Maskottchen, Icons
- `docs/`: Konzepte, u. a. `docs/Technologie.md` und `docs/User-Stories.md`
- `Dokumentation.md`: laufendes Arbeitsprotokoll

## Technologie

Android und Apple werden nativ entwickelt, ohne gemeinsame Codebasis. Details in `docs/Technologie.md`.

- Web: TypeScript, React, Vite, PWA
- Android: Kotlin, Jetpack Compose, Material 3, Gradle (Kotlin DSL)
- Apple: Swift 6, SwiftUI, SwiftData. Ein Xcode-Projekt mit iOS- und watchOS-App und dem gemeinsamen Swift Package `RechenmausKern`
- Gemeinsame Inhalte als JSON in `shared/inhalte/`. Jede Plattform prüft ihre Logik mit den Testfällen aus `shared/inhalte/testfaelle/`.

## Befehle

- Web (`apps/web/`): `npm run build`, `npm test`, `npm run lint`
- Android (`apps/android/`): `./gradlew assembleDebug testDebugUnitTest`
- Apple (`apps/apple/`): `(cd RechenmausKern && swift test)` und `xcodebuild -project Rechenmaus.xcodeproj -scheme Rechenmaus -destination 'generic/platform=iOS' CODE_SIGNING_ALLOWED=NO build`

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

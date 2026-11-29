---
title: Rechenmaus – Technologie
created: 2026-11-29
updated: 2026-11-29
tags:
  - projekt/rechenmaus
  - technik
---

# Technologie

Jede Plattform bekommt eine eigene App mit ihrer passenden Technik. Android und Apple werden nativ entwickelt. Gemeinsam sind nur die Inhalte in `shared/`. Fortschritt in [[Dokumentation]].

## Überblick

> [!important] Daten als Markdown
> Alle Daten werden lokal als Markdown-Dateien im Obsidian-Format gespeichert, ohne Datenbank. Format und Speicherorte in [[Datenspeicherung]].

| Plattform | Sprache | UI | Daten (Markdown-Dateien) | Tests |
|---|---|---|---|---|
| Web (Desktop und mobil) | TypeScript | React + Vite, als PWA | Origin Private File System, Export/Import | Vitest, Playwright |
| Android (Smartphone und Tablet) | Kotlin | Jetpack Compose, Material 3 | Storage Access Framework | JUnit, Compose UI Test |
| iOS (iPhone und iPad) | Swift 6 | SwiftUI | Dokumente-Ordner (Dateien-App) | Swift Testing, XCUITest |
| watchOS | Swift 6 | SwiftUI | lokal, Übertragung ans iPhone | Swift Testing |

## Mindestversionen und Versionsstände

Mindestversionen festgelegt am 2026-11-29: Ältere Schul-iPads und günstige Android-Tablets sollen die App noch nutzen können.

| Plattform | Mindestversion | Werkzeuge im Projekt |
|---|---|---|
| iOS / iPadOS | 18 | Xcode 27.2, Swift 6 |
| watchOS | 11 | Xcode 27.2, Swift 6 |
| Android | 8 (API 26), Ziel API 37 | AGP 9.5.3, Gradle 9.9.3, Kotlin 2.4.21, Compose BOM 2026.11.01 |
| Web | aktuelle Browser | React 19, Vite 8, TypeScript 7, vite-plugin-pwa 2 |

## Web – `apps/web/`

- **TypeScript** mit **React** und **Vite** als Build-Werkzeug.
- **PWA** (Progressive Web App, über `vite-plugin-pwa`): Die App läuft offline und lässt sich auf Tablets und Smartphones zum Startbildschirm hinzufügen.
- Responsives Layout für Desktop, Tablet und Smartphone, große Touch-Flächen für Kinderhände.
- Daten als Markdown-Dateien im **Origin Private File System** des Browsers, mit Export und Import.
- Tests: **Vitest** (Logik), **Playwright** (Oberfläche im Browser).

## Android – `apps/android/`

- **Kotlin** mit **Jetpack Compose** und **Material 3**, nativ.
- Build mit **Gradle (Kotlin DSL)** und Version Catalog (`libs.versions.toml`).
- **kotlinx.serialization** liest die gemeinsamen Inhalte (JSON).
- Daten als Markdown-Dateien in einem Ordner, den Eltern über das **Storage Access Framework** auswählen.
- Layouts für Smartphone und Tablet (Window Size Classes).
- Tests: **JUnit** und **Compose UI Test**.

## Apple – `apps/apple/`

- **Swift 6** mit **SwiftUI**, nativ.
- Ein Xcode-Projekt mit zwei Apps:
  - **iOS-App** als Universal-App für iPhone und iPad
  - **watchOS-App** mit kurzen Übungen (z. B. Kopfrechnen bis 10)
- Ein gemeinsames **Swift Package** `RechenmausKern` mit Aufgabenlogik und Inhalten, das beide Apps nutzen.
- Daten als Markdown-Dateien im Dokumente-Ordner der App (sichtbar in der Dateien-App). Die Watch schickt ihre Dateien über **WatchConnectivity** an das iPhone.
- Tests: **Swift Testing**, Oberflächentests mit **XCUITest**.

> [!info] Watch-App
> Die Watch-App läuft eigenständig, braucht also kein iPhone in der Nähe. Sie zeigt nur kurze Aufgaben mit großen Antwortknöpfen.

## Gemeinsam – `shared/`

- `shared/inhalte/`: Themen, Level und Regeln für Aufgaben als **JSON** mit **JSON Schema**. Alle drei Plattformen lesen dieselben Dateien.
- `shared/inhalte/testfaelle/`: Beispielaufgaben mit erwarteten Ergebnissen. Jede Plattform prüft damit in ihren Tests, dass sie gleich rechnet.
- `shared/design/`: Farben, Schriften und Abstände (Design Tokens als JSON), Maskottchen, Icons und Sounds.

> [!warning] Logik dreimal
> Weil die Apps nativ sind, entsteht die Aufgabenlogik dreimal (TypeScript, Kotlin, Swift). Damit die Apps nicht auseinanderlaufen: so viel wie möglich in die JSON-Inhalte legen und die gemeinsamen Testfälle auf jeder Plattform prüfen.

## Vorhandene Werkzeuge auf dem Mac mini (2026-11-29)

| Werkzeug | Stand |
|---|---|
| Xcode | 27.2, Swift 6.4.2 |
| Android Studio | installiert, Android SDK unter `~/Library/Android/sdk` |
| Java | OpenJDK 25.0.4 |
| Node.js / npm | 26.0.0 / 11.14.1 |

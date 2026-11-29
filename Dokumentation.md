---
title: Rechenmaus – Dokumentation
created: 2026-11-29
updated: 2026-11-29
tags:
  - projekt/rechenmaus
  - dokumentation
---

# Rechenmaus – Dokumentation

Arbeitsprotokoll für [[README|Rechenmaus]]: eine Mathe-App für die Grundschule, die mit der 1. Klasse (Mäuseklasse) beginnt.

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

## Offene Fragen

> [!question] Technik
> - Welche Mindestversionen? Vorschlag: iOS/iPadOS 18, watchOS 11, Android 8 (API 26). Ältere Schul-iPads und günstige Android-Tablets sollen damit noch laufen.
> - Wo wird die Web-App gehostet (z. B. GitHub Pages, Netlify oder eigener Server)?

> [!question] Inhalte und Umfang
> - Welche Themen der 1. Klasse kommen zuerst (Zahlen bis 10 oder 20, Plus und Minus, Formen, Mengen)?
> - Kommen später Klasse 2 bis 4 dazu?
> - Mit Konten und Fortschritt für Eltern oder Lehrkräfte, oder ganz ohne Anmeldung?

> [!question] Recht
> - Ist „Rechenmaus“ als Name in den App-Stores und als Marke noch frei (DPMA, EUIPO)?
> - Datenschutz für Kinder (DSGVO): Welche Daten werden überhaupt gespeichert?

## Nächste Schritte

- [ ] Namen prüfen (App Store, Google Play, Markenregister, Domain)
- [x] Technik festlegen
- [ ] Mindestversionen festlegen
- [ ] Projekte anlegen: Vite-Projekt (Web), Android-Studio-Projekt, Xcode-Projekt mit iOS, watchOS und `RechenmausKern`
- [ ] JSON Schema für Inhalte und Testfälle entwerfen
- [ ] Lerninhalte der 1. Klasse in `shared/inhalte/` beschreiben
- [ ] Maskottchen und Farben in `shared/design/` entwerfen

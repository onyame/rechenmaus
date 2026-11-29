---
title: Rechenmaus – Datenspeicherung
created: 2026-11-29
updated: 2026-11-29
tags:
  - projekt/rechenmaus
  - technik
  - daten
---

# Datenspeicherung

Grundsatz für [[README|Rechenmaus]]: **Alle Daten werden lokal als Markdown-Dateien im Obsidian-Format gespeichert.** Technik je Plattform in [[Technologie]], Anforderungen in [[User-Stories]].

> [!important] Grundsatz
> - Daten liegen lokal auf dem Gerät, ohne Server und ohne Konto.
> - Jede Datei ist eine Markdown-Datei mit YAML-Frontmatter und Wikilinks, also direkt in Obsidian lesbar.
> - Die Synchronisation zwischen den Plattformen kommt später. Das Format ist schon jetzt dafür ausgelegt.
> - Später wird ein Obsidian-Vault als Dashboard und Übersicht für Eltern, Lehrkräfte und Kinder eingerichtet.

## Ausbaustufen

| Stufe | Inhalt | Stand |
|---|---|---|
| 1 | Jede App speichert lokal Markdown-Dateien | geplant |
| 2 | Synchronisation zwischen den Plattformen | später |
| 3 | Obsidian-Vault als Dashboard für Eltern, Lehrkräfte und Kinder | später |

## Ordnerstruktur

Die Daten bilden einen Ordner, der später direkt als Obsidian-Vault oder als Teil eines Vaults geöffnet werden kann.

```
Rechenmaus-Daten/
├── Dashboard.md                  ← Übersicht (Stufe 3)
└── Kinder/
    └── mia/
        ├── Profil.md             ← Name, Klasse, Einstellungen
        └── Einheiten/
            ├── 2026-11-29-1015-ipad.md
            └── 2026-11-29-1730-watch.md
```

- **Eine Datei pro Übungseinheit und Gerät.** Der Dateiname besteht aus Datum, Uhrzeit und Gerät. So entstehen nie zwei gleichnamige Dateien auf verschiedenen Geräten.
- **Einheiten werden nach dem Speichern nicht mehr verändert.** Es kommen nur neue Dateien dazu. Dadurch gibt es bei der späteren Synchronisation keine Konflikte.
- **`Profil.md`** ist die einzige Datei, die geändert wird, z. B. wenn sich Einstellungen ändern.

> [!warning] Datei- und Ordnernamen nur mit ASCII
> Die App erzeugt Pfade ohne Umlaute und Leerzeichen (`Einheiten`, `mia`, `2026-11-29-1015-ipad.md`). macOS, Windows, Android und Sync-Dienste speichern Umlaute in Dateinamen teils unterschiedlich. Das führt sonst zu doppelten Dateien. Umlaute stehen nur im Inhalt, z. B. im Anzeigenamen.

## Dateiformat

Die **Frontmatter ist die Datenquelle**: Die Apps lesen und schreiben nur sie. Der Text darunter ist für Menschen gedacht und wird von den Apps jedes Mal neu erzeugt. `format_version` erlaubt spätere Änderungen am Format.

### Profil (`Kinder/<id>/Profil.md`)

````markdown
---
typ: kind
format_version: 1
id: mia
anzeigename: "Mia"
jahrgangsstufe: 1
jahrgangsname: "Ersti"
erstellt: 2026-11-29
tags:
  - rechenmaus/kind
---

# 🐭 Mia

Mia gehört zu den Erstis (1. Klasse).
````

- **`anzeigename`**: der Name, den das Kind beim ersten Start eingibt. Er steht immer in Anführungszeichen, damit Zeichen wie `:` oder `"` die Frontmatter nicht stören.
- **`id`**: wird aus dem Namen erzeugt und ist der Ordnername, nur Kleinbuchstaben, Ziffern und `-` (z. B. „Özlem“ → `oezlem`, „Lena Sophie“ → `lena-sophie`). Ohne verwertbare Buchstaben heißt der Ordner `kind`.
- **`jahrgangsstufe`**: 1 bis 4. **`jahrgangsname`** ist die Bezeichnung wie an der KGS Mainzer Straße: 1 Ersti, 2 Zweiti, 3 Dritti, 4 Vierti.
- Die genaue Ausgabe ist in `shared/inhalte/testfaelle/profil.json` festgelegt. Alle Apps prüfen sich dagegen.

> [!note] Einstellungen folgen später
> Einstellungen wie Ton oder Vorlesen kommen als eigener Block `einstellungen:` in das Profil, sobald es sie gibt.

### Übungseinheit (`Kinder/<id>/Einheiten/<datum>-<uhrzeit>-<gerät>.md`)

````markdown
---
typ: einheit
format_version: 1
kind: "[[Kinder/mia/Profil|Mia]]"
beginn: 2026-11-29T10:15:00+01:00
dauer_sekunden: 312
thema: plus-bis-10
aufgaben: 10
richtig: 8
plattform: ios
geraet: ipad
app_version: 0.1.0
tags:
  - rechenmaus/einheit
---

# Übung am 29.11.2026 um 10:15

[[Kinder/mia/Profil|Mia]] hat 8 von 10 Aufgaben richtig gelöst. 🧀🧀🧀🧀🧀🧀🧀🧀

| Nr. | Aufgabe | Antwort | Richtig | Zeit (s) |
|---|---|---|---|---|
| 1 | 3 + 4 | 7 | ✅ | 4 |
| 2 | 5 + 2 | 8 | ❌ | 6 |
````

> [!tip] Dashboard ohne Zusatz-Plugins
> Weil alle Werte in der Frontmatter stehen, kann das spätere Dashboard sie mit **Obsidian Bases** (ein Kern-Plugin von Obsidian) als Tabellen und Übersichten zeigen, z. B. alle Einheiten eines Kindes oder Richtige pro Woche.

## Speicherort je Plattform

| Plattform | Speicherort (Stufe 1) | Für Obsidian erreichbar |
|---|---|---|
| iOS / iPadOS | Dokumente-Ordner der App, sichtbar in der Dateien-App | ja, über die Dateien-App; später iCloud Drive |
| watchOS | Speicher der Watch-App | nein. Die Watch schickt fertige Dateien an das iPhone (WatchConnectivity) |
| Android | Ordner, den Eltern einmal auswählen (Storage Access Framework), z. B. im Obsidian-Vault | ja |
| Web | Origin Private File System (OPFS) im Browser | nein, nur über Export und Import (z. B. als ZIP) |

> [!warning] Web-App kann keine sichtbaren Dateien schreiben
> Browser erlauben Webseiten keinen freien Zugriff auf Ordner. Ein frei gewählter Ordner (File System Access API) klappt nur in Chrome und Edge am Desktop, nicht in Safari, Firefox oder auf Smartphones. Die Web-App speichert die Markdown-Dateien deshalb im privaten Browser-Speicher und bietet Export und Import an.

> [!danger] Datenschutz
> Die Dateien enthalten Namen und Lernergebnisse von Kindern und sind nicht verschlüsselt. Wer Zugriff auf den Ordner hat, kann sie lesen. Vor Stufe 2 und 3 klären: Wo liegen die Daten, wer darf sie sehen, und reicht ein Spitzname statt des echten Namens?

## Offene Fragen

> [!note] Zurückgestellt
> Diese Fragen werden geklärt, wenn die Grundfunktionen der App fertig sind (siehe Schritt 7 in [[Dokumentation]]).

> [!question] Synchronisation (Stufe 2)
> Mit welchem Weg? Möglich sind z. B. iCloud Drive, Obsidian Sync, Syncthing oder ein eigener Dienst. Android und Web sprechen nicht direkt mit iCloud.

> [!question] Dashboard (Stufe 3)
> - Bekommen Eltern, Lehrkräfte und Kinder einen gemeinsamen Vault oder jeweils einen eigenen?
> - Wie kommen die Daten vieler Kinder zur Lehrkraft, ohne dass Eltern die Daten anderer Kinder sehen?

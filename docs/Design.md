---
title: Rechenmaus – Design
created: 2026-11-29
updated: 2026-12-26
tags:
  - projekt/rechenmaus
  - design
---

# Design

Visuelles Design von [[README|Rechenmaus]]: kindgerecht und orientiert an der KGS Mainzer Straße. Fortschritt in [[Dokumentation]].

## Grundidee

- **Schulfarbe Lila** aus dem Logo „Mainzig Artig – KGS“ der KGS Mainzer Straße, dazu **Käse-Gelb** passend zur Maus.
- **Große, runde Knöpfe** mit einem farbigen „Sockel“ darunter. Sie sehen aus wie echte Tasten und sinken beim Drücken ein.
- **Warmes Papier** als Hintergrund, weiße Karten für zusammengehörige Fragen.
- **Wenig Text, viele Zeichen:** Emojis vor jeder Frage, Zahlen groß, Beschriftungen klein darunter.
- **Gut lesbar:** Alle Textfarben erreichen mindestens 4,5 : 1 Kontrast (WCAG AA).

> [!info] Farben der Website
> Die Website der Schule blockt automatische Abrufe (HTTP 403). Die Farbwelt beruht deshalb auf dem Lila des Logos (`#332565`). Die übrigen Farben sind passend dazu gewählt.

## Farben

Festgelegt in `shared/design/farben.json`. Alle Plattformen nutzen genau diese Werte.

| Name | Wert | Einsatz | Kontrast |
|---|---|---|---|
| Schullila | `#332565` | Logo, Überschriften, Aufgaben, gewählte Knöpfe, Hauptknopf | Weiß darauf 13,2 : 1 |
| Schullila dunkel | `#1F1640` | Sockel unter lila Knöpfen | – |
| Lavendel | `#6A5BB0` | Rahmen nicht gewählter Knöpfe, Nebentexte | 5,6 : 1 auf Weiß |
| Lavendel hell | `#ECE8F7` | Tabellenzeilen, Sockel heller Knöpfe | – |
| Käse | `#FFC233` | Antwortknöpfe, Ring um gewählte Knöpfe | Lila darauf 8,2 : 1 |
| Käse dunkel | `#D99A00` | Sockel unter Antwortknöpfen | – |
| Hintergrund | `#FFF8EC` | Seitenhintergrund | Text darauf 14,3 : 1 |
| Text | `#2A2140` | Fließtext | – |
| Richtig | `#1A7A43` | ✅, „Super!“ | 5,4 : 1 auf Weiß |
| Falsch | `#C42F36` | ❌, „Versuch es noch mal!“, Uhr in den letzten 10 Sekunden | 4,5 : 1 auf Weiß |
| Offen | `#A85607` | ⏰ | 5,3 : 1 auf Weiß |

### Dunkler Modus

> [!info] Android folgt der Systemeinstellung
> Die Werte für den dunklen Modus stehen in `shared/design/farben.json` unter „dunkel“. Android wählt sie über `isSystemInDarkTheme()`, Apple und Web folgen noch.

Auf dunklem Grund ist die Schrift Hell-Lila (`#CDBFFF`), die gewählten Knöpfe und der Hauptknopf sind Mittel-Lila (`#5B4AA8`) mit weißer Schrift (7,0 : 1). Auf Käse-Gelb steht dunkle Schrift (`#1B1433`), weil helle Schrift dort nicht lesbar ist. Der Haken auf Grün ist ebenfalls dunkel. Das Logo wird im dunklen Modus hell eingefärbt.

## Bausteine

| Baustein | Aussehen |
|---|---|
| Wahlknopf | weiß mit Lavendel-Rand und Lila-Schrift. Gewählt: lila Fläche, weiße Schrift, **gelber Ring**. Vier passen immer in eine Reihe. |
| Antwortknopf | Käse-Gelb mit großer lila Zahl, Sockel in dunklem Gelb |
| Hauptknopf („Los geht's!“, „Fertig“) | lila Kapsel mit weißer Schrift |
| Nebenknopf („Meine Tests“) | weiße Kapsel mit lila Rand |
| Kopfleiste | lila Fläche mit **weißem Schullogo** und „Hallo Mia! 🐭“. Nur auf der Startseite (Auswahl). |
| Leiste (Android) | Material-Top-App-Bar auf allen Unterseiten (Üben, Test, Meine Tests, Ergebnis): Titel links, Zurück-Pfeil am Anfang, Käse- und Zeit-Pillen rechts. Hintergrund Papier, Schrift Schullila. |
| Pille | lila Kapsel für 🧀-Zähler, „3 / 10“ und Uhr (rot in den letzten 10 Sekunden) |
| Karte | weiße Fläche mit runden Ecken (28) und leichtem Schatten |
| Tabelle | lila Kopfzeile, Zeilen abwechselnd weiß und Lavendel hell |

Schrift: abgerundete Systemschrift (iOS: SF Rounded; Web: `ui-rounded` mit Ersatzschriften; Android: Systemschrift, fett).

## Symbole (Android)

- **Bedienelemente** nutzen Material Symbols Rounded (gefüllt) als Vektorgrafiken in `apps/android/app/src/main/res/drawable/symbol_*.xml`: Zurück, Löschen, Fertig, Los, Uhr, richtig, falsch, offen. Zurück und Löschen spiegeln sich bei Rechts-nach-links-Sprachen.
- **Emojis** nur als Schmuck (🐭, 🧀, 🎉) und auf den bunten Wahlknöpfen. Für TalkBack haben Käse-Reihe und Zähler eine Beschreibung („4 Käsestücke“).

## Symbole und App-Symbol (Apple)

- Bedienelemente mit SF Symbols: `chevron.backward`, `delete.backward.fill`, `checkmark`, `play.fill`, `timer`, `checkmark.circle.fill`, `xmark.circle.fill`, `clock.fill`.
- App-Symbol für iOS (hell, dunkel, getönt) und watchOS sowie das Startbild erzeugt `werkzeuge/apple_symbole.py` aus denselben Maßen wie das Android-Symbol.

![[bilder/ios-app-symbol.jpg]]

## App-Symbol (Android)

Adaptives Symbol: weißer Mäusekopf mit gelben Innenohren, gelber Nase und lila Schnurrhaaren auf Schul-Lila, dazu eine einfarbige Fassung für themenfarbige Symbole ab Android 13. Alle Teile liegen im sicheren Bereich (Kreis mit Radius 33 um die Mitte von 108 × 108).

![[bilder/android-app-symbol.jpg]]

## Logo

- Quelle: Logo „Mainzig Artig – KGS“ von der Website der KGS Mainzer Straße.
- `shared/design/logo/`: zugeschnitten, **Hintergrund durchsichtig**, in Lila (für helle Flächen) und Weiß (für die lila Kopfleiste), je 512 und 1024 Pixel breit.
- Einsatz: groß in Lila auf der Anmeldeseite, klein in Weiß in der Kopfleiste der Auswahlseite.
- Kopien je Plattform: `apps/web/public/`, `apps/android/app/src/main/res/drawable-nodpi/`, `apps/apple/Rechenmaus/Assets.xcassets/`.

> [!warning] Nutzungsrechte
> Das Logo gehört der KGS Mainzer Straße. Vor einer Veröffentlichung der App (App Store, Google Play, öffentliche Website oder öffentliches Repository) die Erlaubnis der Schule einholen.

## Screenshots

Web auf dem Handy (390 × 844), automatisch mit Chrome durchgeklickt:

![[bilder/design-web-handy.jpg]]

Web auf dem Tablet (1024 × 768):

![[bilder/design-web-tablet.jpg]]

Android auf dem Moto g6 plus (Android 9):

![[bilder/design-android-moto-1.jpg]]

![[bilder/design-android-moto-2.jpg]]

---
title: Rechenmaus – Aufgaben
created: 2026-11-29
updated: 2026-11-29
tags:
  - projekt/rechenmaus
  - inhalte
---

# Aufgaben

Welche Aufgaben [[README|Rechenmaus]] stellt und nach welchen Regeln sie entstehen. Anforderungen in [[User-Stories]], Fortschritt in [[Dokumentation]].

## Auswahl

Vor dem Üben wählt das Kind eine oder mehrere **Rechenarten** und den **Zahlenraum**.

| Rechenart | Zeichen | Im Knopf | ID |
|---|---|---|---|
| Addition | `+` | Plus | `plus` |
| Subtraktion | `−` | Minus | `minus` |
| Multiplikation | `·` | Mal | `mal` |
| Division | `:` | Geteilt | `geteilt` |

Zahlenraum: **bis 10, bis 20, bis 100, bis 1000**.

> [!info] Kombinationen
> Rechenarten lassen sich kombinieren, z. B. Plus und Minus oder alle vier. Antippen wählt eine Rechenart an oder ab, mindestens eine bleibt immer gewählt. Jede Aufgabe bekommt zufällig eine der gewählten Rechenarten, gleich wahrscheinlich. Angezeigt wird die Auswahl immer in der Reihenfolge Plus, Minus, Mal, Geteilt, z. B. „Plus, Minus und Mal bis 20“.

> [!tip] Vorauswahl nach Jahrgang
> Die Auswahl ist mit **Plus** und dem Zahlenraum des Jahrgangs vorbelegt. Das Kind kann beides ändern.
>
> | Jahrgang | vorgewählter Zahlenraum |
> |---|---|
> | Ersti | bis 20 |
> | Zweiti | bis 100 |
> | Dritti, Vierti | bis 1000 |

## Modi

| Modus | Ablauf | Gespeichert |
|---|---|---|
| 🏋️ **Üben** | Ohne Zeitbegrenzung. Bei einer falschen Antwort darf das Kind es noch einmal versuchen. Nach einer richtigen Antwort kommt die nächste Aufgabe. | nein (noch nicht) |
| 📝 **Test** | Das Kind wählt Anzahl der Aufgaben (**5, 10, 20, 30**) und die Zeit für alle Aufgaben zusammen (**1, 2, 5, 10 Minuten**). Jede Aufgabe wird nur einmal beantwortet, ohne Rückmeldung während des Tests. Oben laufen Fortschritt (z. B. „3 / 10“) und Restzeit mit. | ja, als Markdown ([[Datenspeicherung]]) |

- **Vorauswahl im Test:** 10 Aufgaben in 5 Minuten.
- **Ende des Tests:** wenn alle Aufgaben beantwortet sind oder die Zeit abgelaufen ist. Nicht beantwortete Aufgaben zählen als **offen** (⏰).
- **Auswertung:** Direkt danach erscheint eine Seite mit „8 von 10 richtig“, Käsestücken, richtig, falsch und offen, der gebrauchten Zeit und einer Liste aller Aufgaben mit Lösung, Antwort und ✅, ❌ oder ⏰.
- **📊 Meine Tests:** Die Seite ist von der Auswahlseite aus erreichbar und zeigt alle gespeicherten Tests, die neuesten zuerst, mit Datum, Aufgabenart, Richtigen und Zeit.
- **Abbrechen:** ⬅️ bricht einen Test ab. Er wird dann nicht gespeichert.

## Antwortart

Auf der Auswahlseite wählt das Kind unter „✍️ Wie möchtest du antworten?“:

| Antwortart | Knopf | So geht es |
|---|---|---|
| `auswahl` (vorgewählt) | 👆 Auswählen | drei Antworten zur Auswahl (siehe unten) |
| `eingabe` | 🔢 Eintippen | Zahlenfeld mit 1–9, 0, ⌫ (löschen) und ✔ (fertig). Am Computer gehen auch die Zifferntasten, Rücktaste und Eingabetaste. |

- Die App nutzt ein **eigenes Zahlenfeld** statt der Handy-Tastatur. Es ist überall gleich groß und kindgerecht.
- Höchstens so viele Ziffern wie der Zahlenraum hat (bis 20: 2 Ziffern, bis 1000: 4 Ziffern), keine führende Null.
- ✔ geht erst, wenn eine Zahl eingetippt ist.
- **Üben:** Bei einer falschen Zahl wird das Feld geleert und „Versuch es noch mal!“ erscheint.
- **Test:** ✔ speichert die Antwort, danach kommt die nächste Aufgabe.
- Eintippen ist schwerer als Auswählen, weil sich nicht raten lässt. Gespeicherte Tests halten deshalb die Antwortart fest (`antwortart` in [[Datenspeicherung]]).

> [!tip] Letzte Auswahl bleibt
> Nach dem Üben oder einem Test zeigt die Auswahlseite wieder die zuletzt gewählten Einstellungen (Modus, Rechenarten, Zahlenraum, Antwortart, Anzahl, Zeit). Nach einem Neustart der App gilt wieder die Vorauswahl.

## Regeln für gültige Aufgaben

Alle Zahlen (Aufgabe und Ergebnis) sind ganze Zahlen von 0 bis zum Zahlenraum *N*.

| Rechenart | Aufgabe `a ∘ b` ist gültig, wenn … |
|---|---|
| Plus | `a ≥ 0`, `b ≥ 0`, `a + b ≤ N` |
| Minus | `0 ≤ b ≤ a ≤ N` (kein negatives Ergebnis) |
| Mal | `a ≥ 0`, `b ≥ 0`, `a · b ≤ N` und mindestens ein Faktor ist höchstens 10 |
| Geteilt | `1 ≤ b ≤ 10`, `0 ≤ a ≤ N` und `a` ist ohne Rest durch `b` teilbar |

> [!info] Warum ein Faktor bis 10?
> Mal und Geteilt bauen auf dem Einmaleins auf. Auch im Zahlenraum bis 1000 bleibt ein Faktor bzw. der Teiler klein, z. B. `7 · 142` oder `840 : 7`.

## So entstehen die Aufgaben

| Rechenart | Erzeugung |
|---|---|
| Plus | Ergebnis `s` zufällig von 1 bis *N*, dann `a` zufällig von 0 bis `s`, `b = s − a` |
| Minus | `a` zufällig von 1 bis *N*, `b` zufällig von 0 bis `a` |
| Mal | ein Faktor zufällig von 1 bis 10 (höchstens *N*), der andere von 1 bis `N / Faktor`. Die Reihenfolge ist zufällig. |
| Geteilt | Teiler `b` zufällig von 1 bis 10 (höchstens *N*), Ergebnis `q` von 1 bis `N / b`, `a = b · q` |

## Antwortmöglichkeiten beim Auswählen

Bei der Antwortart „Auswählen“ wählt das Kind aus **drei Antworten**: das richtige Ergebnis und zwei falsche in der Nähe.

- Abstand der falschen Antworten zum Ergebnis: 1 oder 2, ab Zahlenraum 100 auch 10
- Alle Antworten liegen zwischen 0 und *N* und sind verschieden.
- Die Reihenfolge ist zufällig.

## Gemeinsame Testfälle

`shared/inhalte/testfaelle/aufgaben.json` legt Rechenarten, Zahlenräume, Beispielergebnisse und gültige bzw. ungültige Aufgaben fest. Jede Plattform prüft sich dagegen. Außerdem erzeugt jede Plattform in ihren Tests viele zufällige Aufgaben und prüft, dass alle gültig sind und die Antwortmöglichkeiten den Regeln folgen.

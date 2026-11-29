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

Vor dem Üben wählt das Kind die **Rechenart** und den **Zahlenraum**.

| Rechenart | Zeichen | Im Knopf | ID |
|---|---|---|---|
| Addition | `+` | Plus | `plus` |
| Subtraktion | `−` | Minus | `minus` |
| Multiplikation | `·` | Mal | `mal` |
| Division | `:` | Geteilt | `geteilt` |

Zahlenraum: **bis 10, bis 20, bis 100, bis 1000**.

> [!tip] Vorauswahl nach Jahrgang
> Die Auswahl ist mit **Plus** und dem Zahlenraum des Jahrgangs vorbelegt. Das Kind kann beides ändern.
>
> | Jahrgang | vorgewählter Zahlenraum |
> |---|---|
> | Ersti | bis 20 |
> | Zweiti | bis 100 |
> | Dritti, Vierti | bis 1000 |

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

## Antwortmöglichkeiten

Das Kind wählt aus **drei Antworten**: das richtige Ergebnis und zwei falsche in der Nähe.

- Abstand der falschen Antworten zum Ergebnis: 1 oder 2, ab Zahlenraum 100 auch 10
- Alle Antworten liegen zwischen 0 und *N* und sind verschieden.
- Die Reihenfolge ist zufällig.

## Gemeinsame Testfälle

`shared/inhalte/testfaelle/aufgaben.json` legt Rechenarten, Zahlenräume, Beispielergebnisse und gültige bzw. ungültige Aufgaben fest. Jede Plattform prüft sich dagegen. Außerdem erzeugt jede Plattform in ihren Tests viele zufällige Aufgaben und prüft, dass alle gültig sind und die Antwortmöglichkeiten den Regeln folgen.

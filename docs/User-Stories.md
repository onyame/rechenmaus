---
title: Rechenmaus – User Stories
created: 2026-11-29
updated: 2026-11-29
tags:
  - projekt/rechenmaus
  - user-stories
---

# User Stories

Anforderungen an [[README|Rechenmaus]] aus Sicht der Nutzerinnen und Nutzer. Umsetzung und Fortschritt in [[Dokumentation]], Technik in [[Technologie]].

## Rollen

| Rolle | Beschreibung |
|---|---|
| **Kind** | Schülerin oder Schüler der 1. Klasse (Mäuseklasse), 6–7 Jahre alt, liest noch wenig |
| **Eltern** | begleiten das Üben zu Hause |
| **Lehrkraft** | setzt die App im Unterricht ein |

## Aufbau einer Story

> [!info] Vorlage
> ```markdown
> ### US-000 – Kurzer Titel
>
> | Rolle | Priorität | Status | Plattformen |
> |---|---|---|---|
> | Kind | Muss | Entwurf | Web, Android, iOS, watchOS |
>
> **Als** … **möchte ich** … **damit** …
>
> **Akzeptanzkriterien**
> - [ ] …
> ```

- **Nummern:** fortlaufend (`US-001`, `US-002` …), nie neu vergeben, auch nicht nach dem Löschen einer Story.
- **Priorität:** Muss · Soll · Kann
- **Status:** Entwurf → Bereit → In Arbeit → Fertig (oder Verworfen)
- **Plattformen:** Web, Android, iOS, watchOS

## Übersicht

| Nr. | Titel | Rolle | Priorität | Status |
|---|---|---|---|---|
| [[#US-001 – Plus-Aufgabe lösen\|US-001]] | Plus-Aufgabe lösen | Kind | Muss | In Arbeit |
| [[#US-002 – Rückmeldung zur Antwort\|US-002]] | Rückmeldung zur Antwort | Kind | Muss | In Arbeit |
| [[#US-003 – Ohne Lesen bedienen\|US-003]] | Ohne Lesen bedienen | Kind | Muss | Entwurf |
| [[#US-004 – Ohne Internet üben\|US-004]] | Ohne Internet üben | Kind | Muss | Entwurf |
| [[#US-005 – Kurz auf der Apple Watch üben\|US-005]] | Kurz auf der Apple Watch üben | Kind | Soll | Entwurf |

## Stories

### US-001 – Plus-Aufgabe lösen

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind | Muss | In Arbeit | Web, Android, iOS, watchOS |

**Als** Kind **möchte ich** eine Plus-Aufgabe sehen und die Antwort antippen, **damit** ich rechnen üben kann.

**Akzeptanzkriterien**
- [x] Die Aufgabe steht groß in der Mitte, z. B. „3 + 4 = ?“.
- [x] Es gibt mehrere große Antwortknöpfe zur Auswahl.
- [ ] Die Aufgaben wechseln und kommen aus `shared/inhalte/`.

> [!note] Stand
> Alle Apps zeigen bisher eine feste Beispielaufgabe (Schritt 4 in [[Dokumentation]]).

### US-002 – Rückmeldung zur Antwort

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind | Muss | In Arbeit | Web, Android, iOS, watchOS |

**Als** Kind **möchte ich** sofort sehen, ob meine Antwort richtig ist, **damit** ich weiß, ob ich es noch einmal versuchen soll.

**Akzeptanzkriterien**
- [x] Bei einer richtigen Antwort erscheint ein Lob („Super! 🧀“).
- [x] Bei einer falschen Antwort erscheint eine freundliche Aufforderung, es noch einmal zu versuchen.
- [ ] Die Rückmeldung ist auch ohne Lesen verständlich (Bild, Ton oder Animation der Maus).

### US-003 – Ohne Lesen bedienen

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind | Muss | Entwurf | Web, Android, iOS, watchOS |

**Als** Kind, das noch kaum lesen kann, **möchte ich** die App mit Bildern, Symbolen und Tönen bedienen, **damit** ich ohne Hilfe üben kann.

**Akzeptanzkriterien**
- [ ] Alle wichtigen Knöpfe haben ein Bild oder Symbol.
- [ ] Aufgaben können vorgelesen werden.
- [ ] Touch-Flächen sind groß genug für Kinderhände.

### US-004 – Ohne Internet üben

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind | Muss | Entwurf | Web, Android, iOS, watchOS |

**Als** Kind **möchte ich** auch ohne Internet üben, **damit** ich z. B. im Auto oder in der Schule ohne WLAN rechnen kann.

**Akzeptanzkriterien**
- [ ] Alle Aufgaben sind in der App enthalten.
- [ ] Die Web-App funktioniert nach dem ersten Öffnen offline (PWA).
- [ ] Der Fortschritt wird auf dem Gerät gespeichert.

### US-005 – Kurz auf der Apple Watch üben

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind | Soll | Entwurf | watchOS |

**Als** Kind **möchte ich** auf der Apple Watch schnell ein paar Aufgaben rechnen, **damit** ich zwischendurch üben kann.

**Akzeptanzkriterien**
- [ ] Kurze Aufgaben (z. B. Kopfrechnen bis 10) passen auf das kleine Display.
- [ ] Die Watch-App funktioniert ohne iPhone in der Nähe.
- [ ] Der Fortschritt wird mit dem iPhone abgeglichen.

## Ideen und offene Punkte

> [!question] Noch keine Stories für Eltern und Lehrkräfte
> Erst muss geklärt werden, ob es Konten und Fortschrittsanzeigen gibt (siehe „Offene Fragen“ in [[Dokumentation]]). Danach folgen Stories z. B. zu Lernfortschritt, Übungszeit oder dem Einsatz im Unterricht.

---
title: Rechenmaus – User Stories
created: 2026-11-29
updated: 2026-12-26
tags:
  - projekt/rechenmaus
  - user-stories
---

# User Stories

Anforderungen an [[README|Rechenmaus]] aus Sicht der Nutzerinnen und Nutzer. Umsetzung und Fortschritt in [[Dokumentation]], Technik in [[Technologie]], Daten in [[Datenspeicherung]].

## Rollen

| Rolle | Beschreibung |
|---|---|
| **Kind** | Schülerin oder Schüler der 1. Klasse (Ersti), 6–7 Jahre alt, liest noch wenig |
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
- **Plattformen:** Web, Android, iOS, watchOS, Obsidian (für das Dashboard)

## Übersicht

| Nr. | Titel | Rolle | Priorität | Status |
|---|---|---|---|---|
| [[#US-001 – Plus-Aufgabe lösen\|US-001]] | Plus-Aufgabe lösen | Kind | Muss | In Arbeit |
| [[#US-002 – Rückmeldung zur Antwort\|US-002]] | Rückmeldung zur Antwort | Kind | Muss | In Arbeit |
| [[#US-003 – Ohne Lesen bedienen\|US-003]] | Ohne Lesen bedienen | Kind | Muss | Entwurf |
| [[#US-004 – Ohne Internet üben\|US-004]] | Ohne Internet üben | Kind | Muss | Entwurf |
| [[#US-005 – Kurz auf der Apple Watch üben\|US-005]] | Kurz auf der Apple Watch üben | Kind | Soll | Entwurf |
| [[#US-006 – Übungen als Markdown speichern\|US-006]] | Übungen als Markdown speichern | Eltern | Muss | Entwurf |
| [[#US-007 – Daten zwischen Geräten abgleichen\|US-007]] | Daten zwischen Geräten abgleichen | Eltern | Soll | Entwurf |
| [[#US-008 – Fortschritt im Obsidian-Dashboard sehen (Eltern)\|US-008]] | Fortschritt im Obsidian-Dashboard sehen | Eltern | Soll | Entwurf |
| [[#US-009 – Klassenübersicht im Obsidian-Dashboard\|US-009]] | Klassenübersicht im Obsidian-Dashboard | Lehrkraft | Kann | Entwurf |
| [[#US-010 – Eigene Erfolge im Obsidian-Dashboard sehen\|US-010]] | Eigene Erfolge im Obsidian-Dashboard sehen | Kind | Kann | Entwurf |
| [[#US-011 – Name und Klasse beim ersten Start angeben\|US-011]] | Name und Klasse beim ersten Start angeben | Kind | Muss | In Arbeit |
| [[#US-012 – Rechenart und Zahlenraum wählen\|US-012]] | Rechenart und Zahlenraum wählen | Kind | Muss | In Arbeit |
| [[#US-013 – Üben ohne Zeitbegrenzung\|US-013]] | Üben ohne Zeitbegrenzung | Kind | Muss | In Arbeit |
| [[#US-014 – Test mit Aufgabenzahl und Zeit\|US-014]] | Test mit Aufgabenzahl und Zeit | Kind | Muss | In Arbeit |
| [[#US-015 – Testergebnisse speichern und auswerten\|US-015]] | Testergebnisse speichern und auswerten | Kind, Eltern | Muss | In Arbeit |
| [[#US-016 – Ergebnis eintippen\|US-016]] | Ergebnis eintippen | Kind | Muss | In Arbeit |
| [[#US-017 – Knobelei: verliebte Zahlen\|US-017]] | Knobelei: verliebte Zahlen | Kind | Kann | Entwurf |

## Stories

### US-001 – Plus-Aufgabe lösen

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind | Muss | In Arbeit | Web, Android, iOS, watchOS |

**Als** Kind **möchte ich** eine Plus-Aufgabe sehen und die Antwort antippen, **damit** ich rechnen üben kann.

**Akzeptanzkriterien**
- [x] Die Aufgabe steht groß in der Mitte, z. B. „3 + 4 = ?“.
- [x] Es gibt mehrere große Antwortknöpfe zur Auswahl.
- [x] Die Aufgaben wechseln: Nach einer richtigen Antwort kommt automatisch eine neue zufällige Aufgabe (siehe [[#US-012 – Rechenart und Zahlenraum wählen|US-012]]).

> [!note] Stand
> Seit Schritt 10 in [[Dokumentation]] gibt es zufällige Aufgaben aller vier Rechenarten. Die Regeln stehen in [[Aufgaben]].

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
- [ ] Der Fortschritt wird auf dem Gerät gespeichert (siehe [[#US-006 – Übungen als Markdown speichern|US-006]]).

### US-005 – Kurz auf der Apple Watch üben

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind | Soll | Entwurf | watchOS |

**Als** Kind **möchte ich** auf der Apple Watch schnell ein paar Aufgaben rechnen, **damit** ich zwischendurch üben kann.

**Akzeptanzkriterien**
- [ ] Kurze Aufgaben (z. B. Kopfrechnen bis 10) passen auf das kleine Display.
- [ ] Die Watch-App funktioniert ohne iPhone in der Nähe.
- [ ] Der Fortschritt wird mit dem iPhone abgeglichen.

### US-006 – Übungen als Markdown speichern

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Eltern | Muss | Entwurf | Web, Android, iOS, watchOS |

**Als** Elternteil **möchte ich**, dass die App jede Übung als Markdown-Datei auf dem Gerät speichert, **damit** die Daten bei uns bleiben und ich sie mit Obsidian öffnen kann.

**Akzeptanzkriterien**
- [ ] Nach jeder Übungseinheit entsteht eine Datei im Format aus [[Datenspeicherung]].
- [ ] Die Datei hat YAML-Frontmatter und Wikilinks und lässt sich ohne Fehler in Obsidian öffnen.
- [ ] Es wird kein Konto und kein Server gebraucht.
- [ ] iOS und Android: Die Dateien liegen in einem Ordner, den ich mit Obsidian öffnen kann.
- [ ] Web: Ich kann die Dateien exportieren und wieder importieren.

### US-007 – Daten zwischen Geräten abgleichen

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Eltern | Soll | Entwurf | Web, Android, iOS, watchOS |

**Als** Elternteil **möchte ich**, dass die Übungen meines Kindes auf allen Geräten zusammenkommen, **damit** es egal ist, ob es am Tablet, am Smartphone oder an der Watch geübt hat.

**Akzeptanzkriterien**
- [ ] Übungen von allen Geräten erscheinen im selben Datenordner.
- [ ] Beim Abgleich gehen keine Übungen verloren und es entstehen keine doppelten Dateien.

> [!note] Später
> Stufe 2 in [[Datenspeicherung]]. Der Weg der Synchronisation ist noch offen.

### US-008 – Fortschritt im Obsidian-Dashboard sehen (Eltern)

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Eltern | Soll | Entwurf | Obsidian |

**Als** Elternteil **möchte ich** in einem Obsidian-Vault eine Übersicht über die Übungen meines Kindes sehen, **damit** ich weiß, was es schon gut kann und wo es noch üben sollte.

**Akzeptanzkriterien**
- [ ] Ein vorbereitetes `Dashboard.md` zeigt die letzten Übungen, Richtige pro Thema und Übungszeit pro Woche.
- [ ] Das Dashboard braucht keine Community-Plugins (z. B. mit Obsidian Bases).

> [!note] Später
> Stufe 3 in [[Datenspeicherung]].

### US-009 – Klassenübersicht im Obsidian-Dashboard

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Lehrkraft | Kann | Entwurf | Obsidian |

**Als** Lehrkraft **möchte ich** in einem Obsidian-Vault sehen, wie meine Klasse übt, **damit** ich Kinder gezielt unterstützen kann.

**Akzeptanzkriterien**
- [ ] Übersicht pro Kind und pro Thema.
- [ ] Ich sehe nur Kinder meiner Klasse, Eltern sehen nur ihr eigenes Kind.

> [!question] Offen
> Wie kommen die Daten zur Lehrkraft? Siehe [[Datenspeicherung]].

### US-010 – Eigene Erfolge im Obsidian-Dashboard sehen

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind | Kann | Entwurf | Obsidian |

**Als** Kind **möchte ich** sehen, wie viele Käsestücke ich schon gesammelt habe, **damit** ich stolz auf mich sein kann.

**Akzeptanzkriterien**
- [ ] Eine Seite für Kinder zeigt Erfolge mit Bildern und wenig Text.

### US-011 – Name und Klasse beim ersten Start angeben

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind | Muss | In Arbeit | Web, Android, iOS, watchOS |

**Als** Kind **möchte ich** beim ersten Start meinen Namen und meine Klasse angeben, **damit** die App mich ab da mit meinem Namen anspricht und passende Aufgaben zeigt.

**Akzeptanzkriterien**
- [x] Beim ersten Start fragt die App „Wie heißt du?“ und „In welche Klasse gehst du?“. Die Knöpfe zeigen die Zahl und die Bezeichnung: 1 Ersti, 2 Zweiti, 3 Dritti, 4 Vierti.
- [x] „Los geht's!“ geht erst, wenn ein Name eingegeben und eine Klasse gewählt ist. Der Name hat höchstens 20 Zeichen.
- [x] Die Angaben werden als `Kinder/<id>/Profil.md` gespeichert (Format in [[Datenspeicherung]]).
- [x] Bei jedem weiteren Start wird nicht mehr gefragt. Die App begrüßt das Kind mit „Hallo <Name>!“.
- [x] Web, Android und iOS erzeugen genau dieselbe Datei (gemeinsame Testfälle in `shared/inhalte/testfaelle/profil.json`).
- [ ] Die Apple Watch übernimmt Name und Klasse vom iPhone.
- [ ] Name und Klasse lassen sich später ändern.
- [ ] Die Fragen werden vorgelesen (siehe [[#US-003 – Ohne Lesen bedienen|US-003]]).

> [!question] Offen
> - Sollen mehrere Kinder dasselbe Gerät nutzen können, z. B. Geschwister? Bisher gibt es ein Profil pro Gerät.
> - Es gibt Inhalte bisher nur für die 1. Klasse. Was sehen Kinder der Klassen 2 bis 4?

### US-012 – Rechenart und Zahlenraum wählen

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind | Muss | In Arbeit | Web, Android, iOS, watchOS |

**Als** Kind **möchte ich** auswählen, welche Art von Aufgaben ich rechne und bis zu welcher Zahl, **damit** die Aufgaben zu dem passen, was ich gerade lerne.

**Akzeptanzkriterien**
- [x] Rechenart wählbar: Addition (Plus), Subtraktion (Minus), Multiplikation (Mal), Division (Geteilt).
- [x] Rechenarten lassen sich kombinieren (Mehrfachauswahl, mindestens eine). Die Aufgaben werden dann zufällig gemischt.
- [x] Zahlenraum wählbar: bis 10, bis 20, bis 100, bis 1000.
- [x] Vorbelegt mit Plus und dem Zahlenraum des Jahrgangs (Ersti bis 20, Zweiti bis 100, Dritti und Vierti bis 1000).
- [x] Die Aufgaben folgen den Regeln in [[Aufgaben]]: keine negativen Ergebnisse, Geteilt immer ohne Rest, alle Zahlen im gewählten Zahlenraum.
- [x] Nach einer richtigen Antwort kommt automatisch die nächste Aufgabe. Für jede richtige Antwort gibt es ein Käsestück 🧀.
- [x] Mit ⬅️ geht es zurück zur Auswahl.
- [ ] Apple Watch: Auswahl kommt vom iPhone (bisher fest Plus bis 10).
- [ ] Die Übung wird als Einheit gespeichert ([[#US-006 – Übungen als Markdown speichern|US-006]]).

> [!question] Offen

### US-013 – Üben ohne Zeitbegrenzung

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind | Muss | In Arbeit | Web, Android, iOS, watchOS |

**Als** Kind **möchte ich** ohne Zeitdruck üben, **damit** ich in Ruhe nachdenken und es bei Fehlern noch einmal versuchen kann.

**Akzeptanzkriterien**
- [x] Auf der Auswahlseite gibt es den Modus 🏋️ Üben.
- [x] Keine Uhr, kein Ende: Die Aufgaben gehen weiter, bis das Kind mit ⬅️ zurückgeht.
- [x] Nach einer falschen Antwort darf das Kind es noch einmal versuchen.
- [ ] Apple Watch: Modus wählen (bisher nur Üben, Plus bis 10).

### US-014 – Test mit Aufgabenzahl und Zeit

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind | Muss | In Arbeit | Web, Android, iOS |

**Als** Kind **möchte ich** einen Test mit einer festen Zahl von Aufgaben und einer Zeitvorgabe machen, **damit** ich sehe, wie gut und wie schnell ich schon rechnen kann.

**Akzeptanzkriterien**
- [x] Auf der Auswahlseite gibt es den Modus 📝 Test.
- [x] Im Test wähle ich die Anzahl der Aufgaben (5, 10, 20, 30) und die Zeit für alle Aufgaben (1, 2, 5, 10 Minuten).
- [x] Während des Tests sehe ich die Nummer der Aufgabe und die Restzeit. In den letzten 10 Sekunden wird die Uhr rot.
- [x] Jede Aufgabe wird einmal beantwortet. Danach kommt sofort die nächste.
- [x] Der Test endet, wenn alle Aufgaben beantwortet sind oder die Zeit um ist. Nicht beantwortete Aufgaben zählen als offen.
- [x] Mit ⬅️ kann ich den Test abbrechen. Er wird dann nicht gespeichert.

### US-015 – Testergebnisse speichern und auswerten

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind, Eltern | Muss | In Arbeit | Web, Android, iOS |

**Als** Kind oder Elternteil **möchte ich**, dass jedes Testergebnis gespeichert und hinterher ausgewertet wird, **damit** ich sehe, was gut lief und wie ich mich verbessere.

**Akzeptanzkriterien**
- [x] Jeder Test wird als Markdown-Datei in `Kinder/<id>/Einheiten/` gespeichert (Format in [[Datenspeicherung]]).
- [x] Direkt nach dem Test zeigt eine Auswertung: Richtige von allen, richtig, falsch, offen, gebrauchte Zeit und jede Aufgabe mit Lösung und meiner Antwort.
- [x] „📊 Meine Tests“ zeigt alle bisherigen Tests mit Datum, Aufgabenart, Richtigen und Zeit.
- [x] Web, Android und iOS speichern genau dieselbe Datei (gemeinsame Testfälle in `shared/inhalte/testfaelle/test.json`).
- [ ] Einen alten Test antippen und seine Aufgabenliste sehen.
- [ ] Entwicklung über die Zeit, z. B. als Diagramm.

### US-016 – Ergebnis eintippen

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind | Muss | In Arbeit | Web, Android, iOS |

**Als** Kind **möchte ich** das Ergebnis selbst eintippen können statt aus drei Antworten zu wählen, **damit** ich wirklich rechnen muss und nicht raten kann.

**Akzeptanzkriterien**
- [x] Auf der Auswahlseite wähle ich „👆 Auswählen“ oder „🔢 Eintippen“, vorgewählt ist Auswählen.
- [x] Beim Eintippen gibt es ein großes Zahlenfeld mit 0–9, ⌫ und ✔.
- [x] Die Eingabe ist auf die Stellen des Zahlenraums begrenzt, ohne führende Null.
- [x] Geht im Übungs- und im Testmodus.
- [x] Gespeicherte Tests enthalten die Antwortart (`antwortart`).
- [x] Die Auswahlseite merkt sich die zuletzt gewählten Einstellungen.
- [ ] Apple Watch: Eintippen (passt nur eingeschränkt auf das kleine Display).

### US-017 – Knobelei: verliebte Zahlen

| Rolle | Priorität | Status | Plattformen |
|---|---|---|---|
| Kind | Kann | Entwurf | Web, Android, iOS, watchOS |

**Als** Kind **möchte ich** auf einer Karte erklärt bekommen, was verliebte Zahlen sind, und ein Beispielpaar sehen (220 und 284), **damit** ich selbst nach weiteren Paaren suchen kann.

**Akzeptanzkriterien**
- [ ] Eine Karte erklärt verliebte Zahlen mit dem Beispiel 220 und 284.
- [ ] Die Erklärung zeigt die echten Teiler beider Zahlen und ihre Summen.
- [ ] Die Karte liegt auf einem Bildschirm, der noch festzulegen ist (noch offen).
- [ ] Texte stehen in den Ressourcen der jeweiligen Plattform bzw. in den gemeinsamen Testfällen.

## Ideen und offene Punkte

> [!question] Lehrkräfte im Unterricht
> Stories zum Einsatz im Unterricht (z. B. Aufgaben für die Klasse auswählen) folgen, wenn klar ist, wie Daten zur Lehrkraft kommen.

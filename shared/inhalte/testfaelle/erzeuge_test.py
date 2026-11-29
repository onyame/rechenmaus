"""Referenz für gespeicherte Tests: erzeugt test.json.

Aufruf aus diesem Ordner: python3 erzeuge_test.py
Alle Plattformen müssen Dateiname, Markdown und Zusammenfassung genau so erzeugen bzw. lesen.
Format in docs/Datenspeicherung.md.
"""
import json

REIHENFOLGE = ["plus", "minus", "mal", "geteilt"]
ZEICHEN = {"plus": "+", "minus": "−", "mal": "·", "geteilt": ":"}
NAME = {"plus": "Plus", "minus": "Minus", "mal": "Mal", "geteilt": "Geteilt"}
ANTWORTART_TEXT = {"auswahl": "aus drei ausgewählt", "eingabe": "eingetippt"}


def ergebnis(r, a, b):
    return {"plus": a + b, "minus": a - b, "mal": a * b, "geteilt": a // b}[r]


def yaml_text(s):
    return '"' + s.replace("\\", "\\\\").replace('"', '\\"') + '"'


def minuten(s):
    return f"{s // 60}:{s % 60:02d}"


def namen_text(rechenarten):
    """z. B. „Plus“, „Plus und Minus“, „Plus, Minus und Mal“"""
    namen = [NAME[r] for r in rechenarten]
    return namen[0] if len(namen) == 1 else ", ".join(namen[:-1]) + " und " + namen[-1]


def bauen(t):
    arten = [r for r in REIHENFOLGE if r in t["rechenarten"]]
    e = t["eintraege"]
    richtig = sum(1 for x in e if x["antwort"] is not None and x["antwort"] == ergebnis(x["rechenart"], x["a"], x["b"]))
    offen = sum(1 for x in e if x["antwort"] is None)
    falsch = len(e) - richtig - offen
    b = t["beginn"]
    datei = f'{b[0:10]}-{b[11:13]}{b[14:16]}{b[17:19]}-{t["plattform"]}.md'
    link = f'[[Kinder/{t["kind_id"]}/Profil|{t["anzeigename"]}]]'
    zeilen = [
        "---", "typ: test", "format_version: 2", f"kind: {yaml_text(link)}", f"beginn: {b}",
        f'rechenarten: [{", ".join(arten)}]', f'zahlenraum: {t["zahlenraum"]}', f'antwortart: {t["antwortart"]}',
        f"aufgaben: {len(e)}", f"richtig: {richtig}", f"falsch: {falsch}", f"offen: {offen}",
        f'zeit_sekunden: {t["zeit_sekunden"]}', f'dauer_sekunden: {t["dauer_sekunden"]}', f'plattform: {t["plattform"]}',
        "tags:", "  - rechenmaus/test", "---", "",
        f"# 📝 Test am {b[8:10]}.{b[5:7]}.{b[0:4]} um {b[11:16]}", "",
        f"{link} hat {richtig} von {len(e)} Aufgaben richtig gelöst.", "",
        f'- **Aufgaben:** {namen_text(arten)} bis {t["zahlenraum"]}',
        f'- **Antworten:** {ANTWORTART_TEXT[t["antwortart"]]}',
        f'- **Zeit:** {minuten(t["dauer_sekunden"])} von {minuten(t["zeit_sekunden"])} Minuten', "",
        "| Nr. | Aufgabe | Antwort | Bewertung | Zeit (s) |", "|---|---|---|---|---|",
    ]
    for i, x in enumerate(e, 1):
        res = ergebnis(x["rechenart"], x["a"], x["b"])
        zeichen = "⏰" if x["antwort"] is None else "✅" if x["antwort"] == res else "❌"
        antwort = "–" if x["antwort"] is None else str(x["antwort"])
        sekunden = "–" if x["sekunden"] is None else str(x["sekunden"])
        zeilen.append(f'| {i} | {x["a"]} {ZEICHEN[x["rechenart"]]} {x["b"]} = {res} | {antwort} | {zeichen} | {sekunden} |')
    zusammenfassung = {
        "beginn": b, "rechenarten": arten, "zahlenraum": t["zahlenraum"], "antwortart": t["antwortart"], "aufgaben": len(e),
        "richtig": richtig, "falsch": falsch, "offen": offen,
        "zeit_sekunden": t["zeit_sekunden"], "dauer_sekunden": t["dauer_sekunden"],
    }
    return datei, "\n".join(zeilen) + "\n", zusammenfassung


def eintrag(r, a, b, antwort, sekunden):
    return {"rechenart": r, "a": a, "b": b, "antwort": antwort, "sekunden": sekunden}


FAELLE = [
    {"kind_id": "mia", "anzeigename": "Mia", "beginn": "2026-11-29T10:15:30+01:00", "rechenarten": ["plus"],
     "zahlenraum": 20, "antwortart": "auswahl", "zeit_sekunden": 60, "dauer_sekunden": 60, "plattform": "ios",
     "eintraege": [eintrag("plus", 3, 4, 7, 4), eintrag("plus", 5, 2, 8, 6), eintrag("plus", 9, 9, None, None)]},
    {"kind_id": "jo-jojo", "anzeigename": 'Jo "Jojo"', "beginn": "2026-12-01T08:05:09+01:00", "rechenarten": ["geteilt", "mal"],
     "zahlenraum": 100, "antwortart": "eingabe", "zeit_sekunden": 300, "dauer_sekunden": 75, "plattform": "web",
     "eintraege": [eintrag("geteilt", 56, 8, 7, 40), eintrag("mal", 6, 7, 42, 20), eintrag("geteilt", 0, 5, 0, 15)]},
    {"kind_id": "oezlem", "anzeigename": "Özlem", "beginn": "2026-12-24T23:59:00+00:00", "rechenarten": ["minus", "plus", "geteilt"],
     "zahlenraum": 1000, "antwortart": "eingabe", "zeit_sekunden": 600, "dauer_sekunden": 5, "plattform": "android",
     "eintraege": [eintrag("minus", 900, 1, 890, 5), eintrag("plus", 450, 50, None, None)]},
]

# Datei im alten Format 1 (eine Rechenart, ohne antwortart). Sie muss weiterhin lesbar sein.
ALT_V1 = """---
typ: test
format_version: 1
kind: "[[Kinder/mia/Profil|Mia]]"
beginn: 2026-11-28T09:00:00+01:00
rechenart: minus
zahlenraum: 10
aufgaben: 2
richtig: 1
falsch: 1
offen: 0
zeit_sekunden: 120
dauer_sekunden: 30
plattform: web
tags:
  - rechenmaus/test
---

# 📝 Test am 28.11.2026 um 09:00
"""

if __name__ == "__main__":
    ausgabe = {
        "beschreibung": "Testfälle für gespeicherte Tests (Kinder/<id>/Einheiten/<datei>). Erzeugt von erzeuge_test.py. "
        "Alle Plattformen müssen aus 'eingabe' genau 'dateiname' und 'markdown' erzeugen und aus 'markdown' die 'zusammenfassung' lesen. "
        "'alt_v1' ist eine Datei im alten Format 1 und muss weiterhin lesbar sein; fehlt 'antwortart', gilt 'auswahl'. Format in docs/Datenspeicherung.md.",
        "erstellt": "2026-11-29",
        "anzahlen": [5, 10, 20, 30],
        "zeiten_minuten": [1, 2, 5, 10],
        "antwortarten": ["auswahl", "eingabe"],
        "faelle": [],
        "alt_v1": {
            "markdown": ALT_V1,
            "zusammenfassung": {"beginn": "2026-11-28T09:00:00+01:00", "rechenarten": ["minus"], "zahlenraum": 10, "antwortart": "auswahl", "aufgaben": 2,
                                "richtig": 1, "falsch": 1, "offen": 0, "zeit_sekunden": 120, "dauer_sekunden": 30},
        },
    }
    for f in FAELLE:
        datei, md, z = bauen(f)
        ausgabe["faelle"].append({"eingabe": f, "dateiname": datei, "markdown": md, "zusammenfassung": z})
    with open("test.json", "w", encoding="utf-8") as datei:
        datei.write(json.dumps(ausgabe, ensure_ascii=False, indent=2) + "\n")
    print("test.json geschrieben:", len(FAELLE), "Fälle")

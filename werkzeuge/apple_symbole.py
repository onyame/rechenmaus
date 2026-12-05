"""Erzeugt App-Symbole und Startbild für iOS und watchOS (Mäusekopf wie das Android-Symbol).

Aufruf aus dem Projektordner: python3 werkzeuge/apple_symbole.py
Die Maße stammen aus dem Android-Symbol (108 × 108, siehe ic_launcher_vordergrund.xml).
"""
from pathlib import Path

from PIL import Image, ImageDraw

LILA = (0x33, 0x25, 0x65)
GELB = (0xFF, 0xC2, 0x33)
WEISS = (255, 255, 255)
OHREN = [(38.5, 42.5, 13), (69.5, 42.5, 13)]
INNEN = [(38.5, 42.5, 8), (69.5, 42.5, 8)]
KOPF = (54, 62, 19.5)
AUGEN = [(47, 59, 3.2), (61, 59, 3.2)]
NASE = (54, 67.5, 3.4)
SCHNURRHAARE = [((46, 67), (37, 64.5)), ((46, 70), (37, 71.5)), ((62, 67), (71, 64.5)), ((62, 70), (71, 71.5))]


def maus(groesse: int, hintergrund, kopf=WEISS, akzent=GELB, augen=LILA, zoom=1.25, schnurrhaare=True) -> Image.Image:
    """Mäusekopf; `zoom` > 1 vergrößert ihn gegenüber dem Android-Symbol (iOS braucht keinen sicheren Kreis)."""
    s = 4  # überabtasten für glatte Kanten
    w = groesse * s
    bild = Image.new("RGBA", (w, w), hintergrund)
    d = ImageDraw.Draw(bild)
    faktor = w / 108 * zoom
    versatz = w / 2 - 54 * faktor

    def p(x, y):
        return versatz + x * faktor, versatz + (y - 4) * faktor  # etwas nach oben, damit der Kopf mittig wirkt

    def kreis(cx, cy, r, farbe):
        x, y = p(cx, cy)
        d.ellipse([x - r * faktor, y - r * faktor, x + r * faktor, y + r * faktor], fill=farbe)

    for o in OHREN:
        kreis(*o, kopf)
    kreis(*KOPF, kopf)
    for i in INNEN:
        kreis(*i, akzent)
    if schnurrhaare:
        for a, b in SCHNURRHAARE:
            d.line([*p(*a), *p(*b)], fill=augen, width=round(1.3 * faktor))
    for a in AUGEN:
        kreis(*a, augen)
    kreis(*NASE, akzent)
    return bild.resize((groesse, groesse), Image.LANCZOS)


if __name__ == "__main__":
    apple = Path(__file__).resolve().parent.parent / "apps/apple"
    ios = apple / "Rechenmaus/Assets.xcassets"
    watch = apple / "RechenmausWatch/Assets.xcassets"
    (ios / "AppIcon.appiconset").mkdir(parents=True, exist_ok=True)
    (ios / "Startmaus.imageset").mkdir(parents=True, exist_ok=True)
    (watch / "AppIcon.appiconset").mkdir(parents=True, exist_ok=True)

    # iOS: hell (Lila), dunkel (durchsichtig, System legt dunklen Grund darunter), getönt (Graustufen)
    maus(1024, LILA + (255,)).convert("RGB").save(ios / "AppIcon.appiconset/AppIcon.png")
    maus(1024, (0, 0, 0, 0)).save(ios / "AppIcon.appiconset/AppIcon-dunkel.png")
    maus(1024, (0, 0, 0, 255), kopf=(235, 235, 235), akzent=(160, 160, 160), augen=(0, 0, 0)).convert("L").save(
        ios / "AppIcon.appiconset/AppIcon-getoent.png")
    # Startbild: Mäusekopf auf durchsichtigem Grund (200 pt, @3x)
    maus(600, (0, 0, 0, 0), zoom=1.0).save(ios / "Startmaus.imageset/Startmaus.png")
    # watchOS: rund maskiert vom System
    maus(1024, LILA + (255,), zoom=1.15).convert("RGB").save(watch / "AppIcon.appiconset/AppIcon.png")
    print("Symbole geschrieben")

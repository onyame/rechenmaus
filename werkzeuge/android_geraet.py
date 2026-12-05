"""Steuert die Rechenmaus auf einem per USB verbundenen Android-Gerät (für Prüfungen von Hand).

Als Modul nutzen:  import android_geraet as g; g.tippe("Los geht"); g.foto("/tmp/bild.png")
Gerät wählen:      Umgebungsvariable ANDROID_SERIAL (sonst das einzige verbundene Gerät)
"""
import os
import re
import subprocess
import time
from pathlib import Path

ADB = [str(Path.home() / "Library/Android/sdk/platform-tools/adb")]
if os.environ.get("ANDROID_SERIAL"):
    ADB += ["-s", os.environ["ANDROID_SERIAL"]]


def adb(*args: str) -> str:
    return subprocess.run(ADB + list(args), capture_output=True, text=True).stdout


def elemente() -> list[tuple[str, int, int]]:
    """Sichtbare Texte und Beschreibungen mit Mittelpunkt."""
    xml = ""
    for _ in range(5):
        # alte Datei löschen, sonst liest ein fehlgeschlagener Auszug den vorigen Bildschirm
        adb("shell", "rm", "-f", "/sdcard/fenster.xml")
        adb("shell", "uiautomator", "dump", "/sdcard/fenster.xml")
        xml = adb("exec-out", "cat", "/sdcard/fenster.xml")
        if "<hierarchy" in xml:
            break
        time.sleep(0.5)
    ergebnis = []
    for knoten in re.findall(r"<node [^>]*>", xml):
        text = re.search(r' text="([^"]*)"', knoten).group(1)
        beschreibung = re.search(r' content-desc="([^"]*)"', knoten).group(1)
        x1, y1, x2, y2 = map(int, re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', knoten).groups())
        for t in (text, beschreibung):
            if t:
                ergebnis.append((t, (x1 + x2) // 2, (y1 + y2) // 2))
    return ergebnis


def tippe(text: str, genau: bool = False) -> bool:
    for t, x, y in elemente():
        if (t == text) if genau else (text in t):
            adb("shell", "input", "tap", str(x), str(y))
            time.sleep(0.6)
            return True
    print("nicht gefunden:", text)
    return False


def foto(ziel: str) -> None:
    time.sleep(1.0)
    Path(ziel).write_bytes(subprocess.run(ADB + ["exec-out", "screencap", "-p"], capture_output=True).stdout)
    print("Foto", ziel)


def drehen(quer: bool) -> tuple[str, str]:
    """Dreht den Bildschirm; gibt die vorigen Einstellungen zurück (für zuruecksetzen)."""
    vorher = (adb("shell", "settings", "get", "system", "accelerometer_rotation").strip(),
              adb("shell", "settings", "get", "system", "user_rotation").strip())
    adb("shell", "settings", "put", "system", "accelerometer_rotation", "0")
    adb("shell", "settings", "put", "system", "user_rotation", "1" if quer else "0")
    time.sleep(1.5)
    return vorher


def zuruecksetzen(vorher: tuple[str, str]) -> None:
    adb("shell", "settings", "put", "system", "user_rotation", vorher[1])
    adb("shell", "settings", "put", "system", "accelerometer_rotation", vorher[0])


def suche(text: str, genau: bool = False, versuche: int = 6) -> bool:
    """Scrollt nach unten, bis der Text sichtbar ist, und tippt ihn an."""
    for _ in range(versuche):
        if any((t == text) if genau else (text in t) for t, _, _ in elemente()):
            return tippe(text, genau)
        breite, hoehe = map(int, re.search(r"(\d+)x(\d+)", adb("shell", "wm", "size")).groups())
        if adb("shell", "dumpsys", "input").find("SurfaceOrientation: 1") >= 0:
            breite, hoehe = hoehe, breite
        adb("shell", "input", "swipe", str(breite // 2), str(hoehe * 3 // 4), str(breite // 2), str(hoehe // 3), "300")
        time.sleep(0.7)
    print("nicht gefunden:", text)
    return False
